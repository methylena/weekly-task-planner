package utils

val statuses = listOf("not started", "in progress", "complete")
val projectTypes = listOf("chore", "work")

fun isValidDay(day: Int): Boolean = day in 1..7

fun isValidStatus(status: String): Boolean = statuses.contains(status.trim().lowercase())

fun isValidType(type: String): Boolean = projectTypes.contains(type.trim().lowercase())

fun isValidPoints(points: Int): Boolean = points in 1..100

fun readValidDay(prompt: String): Int {
    var day = readNextInt(prompt)
    while (!isValidDay(day)) {
        println("Day must be 1 (Mon) to 7 (Sun).")
        day = readNextInt(prompt)
    }
    return day
}

fun readValidStatus(prompt: String): String {
    var status = readNextLine(prompt)
    while (!isValidStatus(status)) {
        println("Status must be one of: ${statuses.joinToString(", ")}")
        status = readNextLine(prompt)
    }
    return status.trim().lowercase()
}

fun readValidType(prompt: String): String {
    var type = readNextLine(prompt)
    while (!isValidType(type)) {
        println("Type must be one of: ${projectTypes.joinToString(", ")}")
        type = readNextLine(prompt)
    }
    return type.trim().lowercase()
}

fun readValidPoints(prompt: String): Int {
    var points = readNextInt(prompt)
    while (!isValidPoints(points)) {
        println("Points must be 1 to 100.")
        points = readNextInt(prompt)
    }
    return points
}
