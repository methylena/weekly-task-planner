package model

// One TaskProject = one link between a task and a project (many-to-many).
data class TaskProject(
    var taskId: Int = 0,
    var projectId: Int = 0,
    var dayCompleted: Int = 0, // 0 = not completed yet
    var pointsEarned: Int = 0,
)
