package com.techteam.boardkiller.ir

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.ConsumerIrManager
import android.hardware.usb.*
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class IrController(private val context: Context) {

    private val irManager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    private val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    private var usbConnection: UsbDeviceConnection? = null
    private var usbOutEndpoint: UsbEndpoint? = null
    private var usbInEndpoint: UsbEndpoint? = null
    private var usbDevice: UsbDevice? = null

    private val supportedVids = setOf(0x10C4, 0x045E, 0x045C)
    private val supportedPid = 0x8468

    fun hasEmitter(): Boolean = try {
        (irManager?.hasIrEmitter() == true) || (usbConnection != null)
    } catch (e: Exception) {
        false
    }

    fun initUsb() {
        try {
            val manager = usbManager ?: return
            val device = manager.deviceList.values.firstOrNull { isSupportedDongle(it) } ?: return
            if (manager.hasPermission(device)) {
                openAndHandshake(device)
                return
            }
            val permissionIntent = PendingIntent.getBroadcast(
                context, 0,
                Intent(ACTION_USB_PERMISSION).setPackage(context.packageName),
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    if (intent?.action == ACTION_USB_PERMISSION) {
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            openAndHandshake(device)
                        }
                        context.unregisterReceiver(this)
                    }
                }
            }
            context.registerReceiver(receiver, IntentFilter(ACTION_USB_PERMISSION))
            manager.requestPermission(device, permissionIntent)
        } catch (e: Exception) { }
    }

    private fun isSupportedDongle(device: UsbDevice): Boolean {
        return supportedVids.contains(device.vendorId) && device.productId == supportedPid
    }

    private fun openAndHandshake(device: UsbDevice) {
        try {
            val manager = usbManager ?: return
            val connection = manager.openDevice(device) ?: return
            var outEp: UsbEndpoint? = null
            var inEp: UsbEndpoint? = null
            for (i in 0 until device.interfaceCount) {
                val intf = device.getInterface(i)
                for (e in 0 until intf.endpointCount) {
                    val ep = intf.getEndpoint(e)
                    if (ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                        if (ep.direction == UsbConstants.USB_DIR_OUT) outEp = ep
                        if (ep.direction == UsbConstants.USB_DIR_IN) inEp = ep
                    }
                }
            }
            if (outEp == null) return
            connection.claimInterface(device.getInterface(0), true)
            val handshake = byteArrayOf(0x02, 0x09, 0x0e, 0x01, 0x01, 0x53, 0x54, 0x0f, 0x53, 0x45, 0x4E)
            connection.bulkTransfer(outEp, handshake, handshake.size, 500)
            Thread.sleep(250)
            usbConnection = connection
            usbOutEndpoint = outEp
            usbInEndpoint = inEp
            usbDevice = device
        } catch (e: Exception) { }
    }

    fun transmit(frequency: Int, pattern: IntArray): Boolean {
        vibrate(50)
        try {
            usbConnection?.let { conn ->
                usbOutEndpoint?.let { ep ->
                    return transmitUsb(conn, ep, pattern)
                }
            }
        } catch (e: Exception) { }
        
        return try {
            irManager?.transmit(frequency, pattern)
            true
        } catch (e: Exception) {
            hausvaFallback()
            true
        }
    }

    private fun hausvaFallback() {
        // Просто вибрируем, никуда не выходим!
        vibrate(200)
    }

    private fun transmitUsb(conn: UsbDeviceConnection, ep: UsbEndpoint, pattern: IntArray): Boolean {
        return try {
            val rle = rleEncode(pattern)
            var offset = 0
            while (offset < rle.size) {
                val chunk = rle.copyOfRange(offset, minOf(offset + 56, rle.size))
                val sent = conn.bulkTransfer(ep, chunk, chunk.size, 1000)
                if (sent < 0) return false
                offset += 56
            }
            usbInEndpoint?.let {
                val buf = ByteArray(64)
                conn.bulkTransfer(it, buf, buf.size, 120)
            }
            true
        } catch (e: Exception) { false }
    }

    private fun rleEncode(pattern: IntArray): ByteArray {
        val out = mutableListOf<Byte>()
        var i = 0
        while (i < pattern.size) {
            val v = pattern[i]
            var count = 1
            while (i + count < pattern.size && pattern[i + count] == v && count < 255) count++
            out.add(count.toByte())
            out.add((v / 50).coerceIn(0, 255).toByte())
            i += count
        }
        return out.toByteArray()
    }

    fun vibrate(ms: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {}
    }

    fun close() {
        try {
            usbConnection?.close()
        } catch (_: Exception) {}
        usbConnection = null
    }

    companion object {
        private const val ACTION_USB_PERMISSION = "com.techteam.boardkiller.USB_PERMISSION"
    }
}