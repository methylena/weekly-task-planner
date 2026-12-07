package model

/**
 * One link between a task and a project (the join table of the many-to-many relationship).
 *
 * @property taskId The ID of the task.
 * @property projectId The ID of the project.
 * @property dayCompleted The day the task was completed, 1 = Monday ... 7 = Sunday, or 0 if it is not complete yet.
 * @property pointsEarned The points the task earned for this project.
 */
data class TaskProject(
    var taskId: Int = 0,
    var projectId: Int = 0,
    var dayCompleted: Int = 0,
    var pointsEarned: Int = 0,
)
