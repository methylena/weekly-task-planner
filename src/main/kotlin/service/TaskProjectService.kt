package service

import model.Project
import model.Task
import model.TaskProject
import persistence.Serializer

// Full points on the planned day, minus 20% for each day late, never below 0.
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

class TaskProjectService(
    serializerType: Serializer,
    private val taskService: TaskService,
    private val projectService: ProjectService,
) {
    private var serializer: Serializer = serializerType

    private var links = ArrayList<TaskProject>()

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

    fun unassign(
        taskId: Int,
        projectId: Int,
    ): Boolean = links.removeIf { it.taskId == taskId && it.projectId == projectId }

    fun getTaskIdsForProject(projectId: Int): List<Int> {
        val result = ArrayList<Int>()
        for (link in links) {
            if (link.projectId == projectId) result.add(link.taskId)
        }
        return result
    }

    fun tasksOfProject(projectId: Int): List<Task> {
        val result = ArrayList<Task>()
        for (taskId in getTaskIdsForProject(projectId)) {
            val task = taskService.findTask(taskId)
            if (task != null) result.add(task)
        }
        return result
    }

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

    // Returns the points earned, or null if the task does not exist or is already complete.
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

    fun canActivate(projectId: Int): Boolean {
        val tasks = tasksOfProject(projectId)
        if (tasks.isEmpty()) return false
        return tasks.all { it.status == "complete" }
    }

    fun activateProject(projectId: Int): Boolean {
        val project = projectService.findProject(projectId) ?: return false
        if (!canActivate(projectId)) return false
        project.isActive = true
        return true
    }

    fun deleteTask(taskId: Int): Boolean {
        links.removeIf { it.taskId == taskId }
        return taskService.deleteTask(taskId)
    }

    fun deleteProject(projectId: Int): Boolean {
        links.removeIf { it.projectId == projectId }
        return projectService.deleteProject(projectId)
    }

    fun pointsForProject(projectId: Int): Int {
        var total = 0
        for (link in links) {
            if (link.projectId == projectId) total += link.pointsEarned
        }
        return total
    }

    // A task in two projects earns points for both projects, so it counts twice here.
    fun totalPoints(): Int {
        var total = 0
        for (link in links) {
            total += link.pointsEarned
        }
        return total
    }

    fun progressPercent(projectId: Int): Int {
        val tasks = tasksOfProject(projectId)
        if (tasks.isEmpty()) return 0
        var done = 0
        for (task in tasks) {
            if (task.status == "complete") done++
        }
        return done * 100 / tasks.size
    }

    fun numberOfLinks(): Int = links.size

    fun load() {
        val array = serializer.read(Array<TaskProject>::class.java)
        links = array.toCollection(ArrayList())
    }

    fun store() {
        serializer.write(links)
    }
}
