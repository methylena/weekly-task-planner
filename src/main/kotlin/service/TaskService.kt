package service

import model.Task
import persistence.Serializer

class TaskService(serializerType: Serializer){

    private var serializer: Serializer = serializerType

    private var tasks = ArrayList<Task>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addTask(task: Task) {
        task.id = getId()
        task.isArchived = false
        tasks.add(task)
    }



    fun getTasks(): List<Task> {
        return tasks
    }

    fun deleteTask(id: Int): Boolean {
        return tasks.removeIf { it.id == id }
    }

    fun updateTask(id: Int, updated: Task): Boolean {
        val index = tasks.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            tasks[index] = updated
            return true
        }
        return false
    }

    fun archiveTask(id: Int): Boolean {
        for (task in tasks) {
            if (task.id == id && !task.isArchived) {
                task.isArchived = true
                return true
            }
        }
        return false
    }

    fun findTaskById(id: Int): Task? {
        return tasks.find { it.id == id }
    }

    fun numberOfTasks(): Int {
        return tasks.size
    }

    fun numberOfArchivedTasks() = tasks.count { task: Task -> task.isArchived }

    fun numberOfActiveTasks(): Int {
        return tasks.stream()
            .filter { task: Task -> !task.isArchived }
            .count()
            .toInt()
    }

    fun numberOfTasksByCategory(category: String): Int {
        var count = 0

        for (task in tasks) {
            if (task.category == category) {
                count++
            }
        }

        return count
    }


    fun numberOfTasksByPriority(priority: Int): Int {
        return tasks.stream()
            .filter { task: Task -> task.priority == priority }
            .count()
            .toInt()
    }

    fun getActiveTasks(): List<Task> =
            tasks.stream()
                .filter { !it.isArchived }
                .toList()


    fun getArchivedTasks(): List<Task> =
        tasks.stream()
            .filter { it.isArchived }
            .toList()


    fun getTasksByCategory(category: String): List<Task> {
        val result = ArrayList<Task>()

        for (task in tasks) {
            if (task.category.equals(category, ignoreCase = true)) {
                result.add(task)
            }
        }

        return result
    }

    fun getTasksByPriority(priority: Int): List<Task> {
        val result = ArrayList<Task>()

        for (task in tasks) {
            if (task.priority == priority) {
                result.add(task)
            }
        }

        return result
    }

    fun searchTasksByContent(content: String): List<Task> =
        tasks.stream()
            .filter { task -> task.title.contains(content, ignoreCase = true)
                    || task.body.contains(content, ignoreCase = true) }
            .toList()

    fun load() {
        val array = serializer.read(Array<Task>::class.java)
        tasks = array.toCollection(ArrayList())
    }

    //@Throws(Exception::class)
    fun store() {
        serializer.write(tasks)
    }
}