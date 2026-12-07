package model

data class TaskProject(
    var taskId: Int = 0,
    var projectId: Int = 0,
    var dayCompleted: Int = 0,
    var pointsEarned: Int = 0,
)
