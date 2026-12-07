package model

data class Task(
    var taskId: Int = 0,
    var dayOfWeek: Int = 1,
    var title: String = "",
    var description: String = "",
    var status: String = "not started",
    var defaultPoints: Int = 10
) {
    override fun toString(): String =
        "$taskId: ${dayName(dayOfWeek)} | $title | $description | $status | $defaultPoints pts"
}

val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

fun dayName(day: Int): String = days.getOrElse(day - 1) { "?" }
