import io.github.oshai.kotlinlogging.KotlinLogging
import model.Task
import model.dayName
import persistence.JSONSerializer
import service.TaskService
import utils.readNextBoolean
import utils.readNextInt
import utils.readNextLine
import java.io.File

val taskService = TaskService(JSONSerializer(File("tasks.json")))
private val logger = KotlinLogging.logger {}

fun main() {
    logger.info { "Weekly Planner App Starting" }
    runMenu()
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addTask()
            2 -> listAllTasks()
            3 -> listTasksByDay()
            4 -> completeTask()
            5 -> updateTask()
            6 -> deleteTask()
            0 -> logger.info { "Weekly Planner App Exiting" }
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun mainMenu(): Int {
    print(
        """
         > ----------------------------------
         > |      WEEKLY PLANNER APP        |
         > ----------------------------------
         > | TASK MENU                      |
         > |   1) Add a task                |
         > |   2) View all tasks (Week)     |
         > |   3) View tasks by day         |
         > |   4) Mark task as completed    |
         > |   5) Update a task             |
         > |   6) Delete a task             |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">")
    )
    return readNextInt("==>> ")
}

fun addTask() {
    val title = readNextLine("Task Title: ")
    val description = readNextLine("Description: ")
    val day = readDayOfWeek()
    val points = readNextInt("Default points: ")

    taskService.addTask(Task(0, day, title, description, "not started", points))

    println("Task added to ${dayName(day)}")
}

fun listAllTasks() {
    val tasks = taskService.getAllTasks()
    if (tasks.isEmpty()) {
        println("No tasks found for this week.")
    } else {
        tasks.forEach { println(it) }
    }
}

fun listTasksByDay() {
    val day = readDayOfWeek()
    val tasks = taskService.getTasksByDay(day)
    if (tasks.isEmpty()) {
        println("No tasks scheduled for ${dayName(day)}.")
    } else {
        println("--- Tasks for ${dayName(day)} ---")
        tasks.forEach { println(it) }
    }
}

fun completeTask() {
    val id = readNextInt("Enter Task ID to mark as completed: ")

    if (taskService.completeTask(id)) {
        println("Task marked as completed!")
    } else {
        println("Task not found or already completed.")
    }
}

fun updateTask() {
    val id = readNextInt("Enter Task ID: ")
    val title = readNextLine("New Title: ")
    val description = readNextLine("New Description: ")
    val day = readDayOfWeek()
    val points = readNextInt("New default points: ")
    val isCompleted = readNextBoolean("Is completed? (y/n): ")
    val status = if (isCompleted) "complete" else "not started"

    val updated = Task(id, day, title, description, status, points)

    if (taskService.updateTask(id, updated)) {
        println("Task updated")
    } else {
        println("Task not found")
    }
}

fun deleteTask() {
    val id = readNextInt("Enter Task ID: ")

    if (taskService.deleteTask(id)) {
        println("Task deleted")
    } else {
        println("Task not found")
    }
}

// Day is stored as a number (1 = Mon ... 7 = Sun) so tasks sort by day.
fun readDayOfWeek(): Int {
    while (true) {
        println("Select a day: 1) Mon  2) Tue  3) Wed  4) Thu  5) Fri  6) Sat  7) Sun")
        val day = readNextInt("Day (1-7): ")
        if (day in 1..7) return day
        println("Invalid day. Please enter a number between 1 and 7.")
    }
}
