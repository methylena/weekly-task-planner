package model

data class Task(
    var taskId: Int = 0,
    var title: String = "",
    var dayofWeek: String = "",
    var description: Int = 0,
    var status: String = "",
    var defaultPoints: Boolean = false
)
///taskId, dayOfWeek, title, description, status, defaultPoints, toString, список days и dayName())//
{
    override fun toString(): String {
        val status = if (isArchived) "ARCHIVED" else "ACTIVE"
        return "$taskId: $title | $description | Day of Week: $dayofWeek | Category: $status [$status]"
    }
//
}
