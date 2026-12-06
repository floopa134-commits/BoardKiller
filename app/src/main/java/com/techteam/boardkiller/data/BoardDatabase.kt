package com.techteam.boardkiller.data

data class BoardRemote(
    val brand: String,
    val model: String,
    val addressHex: String,
    val commandHex: String,
    val note: String = ""
)

object BoardDatabase {
    val boards = listOf(
        BoardRemote("Promethean", "ActivPanel", "80 00 00 00", "1E 00 00 00", "Power/Off"),
        BoardRemote("Ctouch", "Generic Remote", "01 00 00 00", "1D 00 00 00", "Power"),
        BoardRemote("Boxlight", "Smartboard", "80 00 00 00", "1E 00 00 00", "Power Off"),
        BoardRemote("Philips", "Interactive Display", "00 00 00 00", "0C 00 00 00", "Standby/Off (NEC)"),
        BoardRemote("BenQ", "RE7501", "00 00 00 00", "10 00 00 00", "Power (NEC)"),
        BoardRemote("ViewSonic", "ViewBoard", "00 00 00 00", "0D 00 00 00", "Power Off (NEC)"),
        BoardRemote("Clevertouch", "Generic", "80 00 00 00", "1E 00 00 00", "Power (NEC)")
    )

    val tvs = listOf(
        BoardRemote("Samsung", "TV", "07 00 00 00", "02 00 00 00", "Power"),
        BoardRemote("LG", "TV", "04 00 00 00", "08 00 00 00", "Power"),
        BoardRemote("Sony", "TV", "01 00 00 00", "15 00 00 00", "Power"),
        BoardRemote("Xiaomi", "TV", "FE 00 00 00", "0C 00 00 00", "Power")
    )

    // Для режима "Всё" (Хаус)
    val allDevices = boards + tvs
}