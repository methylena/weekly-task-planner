package service

import model.Project
import model.Task
import model.TaskProject
import persistence.Serializer

/**
 * Works out the points for a completed task: full points on the planned day,
 * minus 20% for each day late, never below 0. Completing a task early gives full points.
 *
 * @param defaultPoints The points the task gives when it is done on time.
 * @param plannedDay The day the task was planned for, 1 = Monday ... 7 = Sunday.
 * @param dayCompleted The day the task was completed.
 * @return The points earned.
 */
fun pointsFor(
    defaultPoints: Int,
    plannedDay: Int,
    dayCompleted: Int,
): Int {
    var daysLate = dayCompleted - plannedDay
    if (daysLate < 0) daysLate = 0
    val percent = 100 - 20 * daysLate
    if (percent <= 0) return 0
    return defaultPoints * percent / 100
}

/**
 * This class manages the many-to-many links between tasks and projects.
 * One task can be in many projects and one project can have many tasks.
 * It also completes tasks, works out points and decides when a project is ready to go.
 *
 * @property serializer A serializer instance for reading and writing the links.
 * @property taskService The service that holds the tasks.
 * @property projectService The service that holds the projects.
 * @constructor Initializes the TaskProjectService with the [serializerType] and both services.
 */
class TaskProjectService(
    serializerType: Serializer,
    private val taskService: TaskService,
    private val projectService: ProjectService,
) {
    private var serializer: Serializer = serializerType

    private var links = ArrayList<TaskProject>()

    /**
     * Adds a task to a project. If the task is not complete, the project is no longer ready to go.
     *
     * @param taskId The ID of the task.
     * @param projectId The ID of the project.
     * @return `true` if the link was added, `false` if an ID does not exist or the link already exists.
     */
    fun assign(
        taskId: Int,
        projectId: Int,
    ): Boolean {
        val task = taskService.findTask(taskId) ?: return false
        val project = projectService.findProject(projectId) ?: return false
        if (links.any { it.taskId == taskId && it.projectId == projectId }) return false
        links.add(TaskProject(taskId, projectId))
        // A new unfinished task means the project is no longer ready to go.
        if (task.status != "complete") project.isActive = false
        return true
    }

    /**
     * Removes a task from a project.
     *
     * @param taskId The ID of the task.
     * @param projectId The ID of the project.
     * @return `true` if the link was removed, `false` if there was no such link.
     */
    fun unassign(
        taskId: Int,
        projectId: Int,
    ): Boolean = links.removeIf { it.taskId == taskId && it.projectId == projectId }

    /**
     * @param projectId The ID of the project.
     * @return The IDs of the tasks in this project.
     */
    fun getTaskIdsForProject(projectId: Int): List<Int> {
        val result = ArrayList<Int>()
        for (link in links) {
            if (link.projectId == projectId) result.add(link.taskId)
        }
        return result
    }

    /**
     * @param projectId The ID of the project.
     * @return The tasks in this project.
     */
    fun tasksOfProject(projectId: Int): List<Task> {
        val result = ArrayList<Task>()
        for (taskId in getTaskIdsForProject(projectId)) {
            val task = taskService.findTask(taskId)
            if (task != null) result.add(task)
        }
        return result
    }

    /**
     * @param taskId The ID of the task.
     * @return The projects that contain this task.
     */
    fun projectsOfTask(taskId: Int): List<Project> {
        val result = ArrayList<Project>()
        for (link in links) {
            if (link.taskId == taskId) {
                val project = projectService.findProject(link.projectId)
                if (project != null) result.add(project)
            }
        }
        return result
    }

    /**
     * Completes a task and stores the earned points in every link of this task.
     *
     * @param taskId The ID of the task.
     * @param dayCompleted The day the task was completed, 1 = Monday ... 7 = Sunday.
     * @return The points earned, or `null` if the task does not exist or is already complete.
     */
    fun completeTask(
        taskId: Int,
        dayCompleted: Int,
    ): Int? {
        val task = taskService.findTask(taskId) ?: return null
        if (task.status == "complete") return null
        val points = pointsFor(task.defaultPoints, task.dayOfWeek, dayCompleted)
        task.status = "complete"
        for (link in links) {
            if (link.taskId == taskId) {
                link.dayCompleted = dayCompleted
                link.pointsEarned = points
            }
        }
        return points
    }

    /**
     * @param projectId The ID of the project.
     * @return `true` if the project has tasks and all of them are complete.
     */
    fun canActivate(projectId: Int): Boolean {
        val tasks = tasksOfProject(projectId)
        if (tasks.isEmpty()) return false
        return tasks.all { it.status == "complete" }
    }

    /**
     * Marks the project as ready to go, but only when [canActivate] allows it.
     *
     * @param projectId The ID of the project.
     * @return `true` if the project is now ready to go, `false` otherwise.
     */
    fun activateProject(projectId: Int): Boolean {
        val project = projectService.findProject(projectId) ?: return false
        if (!canActivate(projectId)) return false
        project.isActive = true
        return true
    }

    /**
     * Deletes a task and all its links to projects.
     *
     * @param taskId The ID of the task.
     * @return `true` if the task was deleted, `false` if there is no task with this ID.
     */
    fun deleteTask(taskId: Int): Boolean {
        links.removeIf { it.taskId == taskId }
        return taskService.deleteTask(taskId)
    }

    /**
     * Deletes a project and all its links to tasks.
     *
     * @param projectId The ID of the project.
     * @return `true` if the project was deleted, `false` if there is no project with this ID.
     */
    fun deleteProject(projectId: Int): Boolean {
        links.removeIf { it.projectId == projectId }
        return projectService.deleteProject(projectId)
    }

    /**
     * @param projectId The ID of the project.
     * @return The sum of the points earned by the tasks of this project.
     */
    fun pointsForProject(projectId: Int): Int {
        var total = 0
        for (link in links) {
            if (link.projectId == projectId) total += link.pointsEarned
        }
        return total
    }

    /**
     * A task in two projects earns points for both projects, so it counts twice here.
     *
     * @return The sum of the points of all links.
     */
    fun totalPoints(): Int {
        var total = 0
        for (link in links) {
            total += link.pointsEarned
        }
        return total
    }

    /**
     * @param projectId The ID of the project.
     * @return The percent of complete tasks in this project, or 0 if the project has no tasks.
     */
    fun progressPercent(projectId: Int): Int {
        val tasks = tasksOfProject(projectId)
        if (tasks.isEmpty()) return 0
        var done = 0
        for (task in tasks) {
            if (task.status == "complete") done++
        }
        return done * 100 / tasks.size
    }

    /**
     * @return The number of task-project links.
     */
    fun numberOfLinks(): Int = links.size

    /**
     * Loads the links from the file of the [serializer].
     */
    fun load() {
        val array = serializer.read(Array<TaskProject>::class.java)
        links = array.toCollection(ArrayList())
    }

    /**
     * Stores the links in the file of the [serializer].
     */
    fun store() {
        serializer.write(links)
    }
}
