package service

import model.Task
import persistence.Serializer

/**
 * This class manages the list of tasks and provides functionality for adding, updating, deleting,
 * searching and filtering tasks. It uses a [Serializer] to load and store the tasks.
 *
 * @property serializer A serializer instance for reading and writing the tasks.
 * @constructor Initializes the TaskService with the specified [serializerType].
 */
class TaskService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var tasks = ArrayList<Task>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds a new [Task] to the list and gives it the next free ID.
     *
     * @param task The [Task] to be added.
     */
    fun addTask(task: Task) {
        task.taskId = getId()
        tasks.add(task)
    }

    /**
     * @return All tasks, sorted by day of the week (Monday first).
     */
    fun getAllTasks(): List<Task> = tasks.sortedBy { it.dayOfWeek }

    /**
     * @param id The ID of the task to find.
     * @return The [Task] with this ID, or `null` if there is no such task.
     */
    fun findTask(id: Int): Task? = tasks.find { it.taskId == id }

    /**
     * Replaces the task with this ID by [updated]. The task keeps its ID.
     *
     * @param id The ID of the task to update.
     * @param updated The new values for the task.
     * @return `true` if the task was updated, `false` if there is no task with this ID.
     */
    fun updateTask(
        id: Int,
        updated: Task,
    ): Boolean {
        val index = tasks.indexOfFirst { it.taskId == id }
        if (index == -1) return false
        updated.taskId = id
        tasks[index] = updated
        return true
    }

    /**
     * @param id The ID of the task to delete.
     * @return `true` if the task was deleted, `false` if there is no task with this ID.
     */
    fun deleteTask(id: Int): Boolean = tasks.removeIf { it.taskId == id }

    /**
     * @return The number of tasks in the list.
     */
    fun numberOfTasks(): Int = tasks.size

    /**
     * @return The number of tasks with the status "complete".
     */
    fun numberOfCompletedTasks(): Int = tasks.count { it.status == "complete" }

    /**
     * @return The number of tasks that are not complete yet.
     */
    fun numberOfIncompleteTasks(): Int = numberOfTasks() - numberOfCompletedTasks()

    /**
     * @param day The day of the week, 1 = Monday ... 7 = Sunday.
     * @return The tasks planned for this day.
     */
    fun getTasksByDay(day: Int): List<Task> = tasks.filter { it.dayOfWeek == day }

    /**
     * @return The tasks that are not complete, sorted by day.
     */
    fun getUnfinishedTasks(): List<Task> = getAllTasks().filter { it.status != "complete" }

    /**
     * @param status The status to look for. Upper or lower case does not matter.
     * @return The tasks with exactly this status, sorted by day.
     */
    fun getTasksByStatus(status: String): List<Task> = getAllTasks().filter { it.status.equals(status.trim(), ignoreCase = true) }

    /**
     * Finds tasks whose title or description contains [text]. Upper or lower case does not matter.
     *
     * @param text The text to search for. Part of a word is enough.
     * @return The matching tasks, sorted by day, or an empty list.
     */
    fun searchTasks(text: String): List<Task> =
        getAllTasks().filter { task ->
            task.title.contains(text, ignoreCase = true) ||
                task.description.contains(text, ignoreCase = true)
        }

    /**
     * Sets the status of the task to "complete".
     *
     * @param id The ID of the task to complete.
     * @return `true` if the task was completed, `false` if it does not exist or is already complete.
     */
    fun completeTask(id: Int): Boolean {
        val task = findTask(id) ?: return false
        if (task.status == "complete") return false
        task.status = "complete"
        return true
    }

    /**
     * Loads the tasks from the file of the [serializer].
     */
    fun load() {
        val array = serializer.read(Array<Task>::class.java)
        tasks = array.toCollection(ArrayList())
        // Continue numbering after the loaded tasks, otherwise new tasks reuse old IDs.
        lastId = (tasks.maxOfOrNull { it.taskId } ?: -1) + 1
    }

    /**
     * Stores the tasks in the file of the [serializer].
     */
    fun store() {
        serializer.write(tasks)
    }
}
