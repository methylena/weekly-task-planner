package model

/**
 * A task planned for one day of the week.
 *
 * @property taskId The unique ID of the task. TaskService sets it.
 * @property dayOfWeek The planned day, 1 = Monday ... 7 = Sunday.
 * @property title The short name of the task.
 * @property description More details about the task.
 * @property status "not started", "in progress" or "complete".
 * @property defaultPoints The points the task gives when it is done on the planned day (1-100).
 */
data class Task(
    var taskId: Int = 0,
    var dayOfWeek: Int = 1,
    var title: String = "",
    var description: String = "",
    var status: String = "not started",
    var defaultPoints: Int = 10,
) {
    override fun toString(): String = "$taskId: ${dayName(dayOfWeek)} | $title | $description | $status | $defaultPoints pts"
}

/** Short names of the days of the week, Monday first. */
val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/**
 * @param day The day of the week, 1 = Monday ... 7 = Sunday.
 * @return The short name of the day, for example "Mon", or "?" for a wrong number.
 */
fun dayName(day: Int): String = days.getOrElse(day - 1) { "?" }
