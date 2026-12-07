package service

import model.Task
import persistence.Serializer

class TaskService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var tasks = ArrayList<Task>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addTask(task: Task) {
        task.taskId = getId()
        tasks.add(task)
    }

    fun getAllTasks(): List<Task> = tasks.sortedBy { it.dayOfWeek }

    fun findTask(id: Int): Task? = tasks.find { it.taskId == id }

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

    fun deleteTask(id: Int): Boolean = tasks.removeIf { it.taskId == id }

    fun numberOfTasks(): Int = tasks.size

    fun numberOfCompletedTasks(): Int = tasks.count { it.status == "complete" }

    fun numberOfIncompleteTasks(): Int = numberOfTasks() - numberOfCompletedTasks()

    fun getTasksByDay(day: Int): List<Task> = tasks.filter { it.dayOfWeek == day }

    fun getUnfinishedTasks(): List<Task> = getAllTasks().filter { it.status != "complete" }

    fun getTasksByStatus(status: String): List<Task> = getAllTasks().filter { it.status.equals(status.trim(), ignoreCase = true) }

    fun searchTasks(text: String): List<Task> =
        getAllTasks().filter { task ->
            task.title.contains(text, ignoreCase = true) ||
                task.description.contains(text, ignoreCase = true)
        }

    fun completeTask(id: Int): Boolean {
        val task = findTask(id) ?: return false
        if (task.status == "complete") return false
        task.status = "complete"
        return true
    }

    fun load() {
        val array = serializer.read(Array<Task>::class.java)
        tasks = array.toCollection(ArrayList())
        // Continue numbering after the loaded tasks, otherwise new tasks reuse old IDs.
        lastId = (tasks.maxOfOrNull { it.taskId } ?: -1) + 1
    }

    fun store() {
        serializer.write(tasks)
    }
}
