import io.github.oshai.kotlinlogging.KotlinLogging


val taskService = TaskService()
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
    val priority = readNextInt("Priority (1-5): ")

    taskService.addTask(
        Task(0, title, description, day, priority, false)
    )

    println("Task added to $day")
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
        println("No tasks scheduled for $day.")
    } else {
        println("--- Tasks for $day ---")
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
    val priority = readNextInt("New Priority (1-5): ")
    val isCompleted = readNextBoolean("Is completed? (y/n): ")

    val updated = Task(id, title, description, day, priority, isCompleted)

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

// Вспомогательная функция для удобного выбора дня недели
fun readDayOfWeek(): DayOfWeek {
    while (true) {
        println("Select a day: 1) Mon  2) Tue  3) Wed  4) Thu  5) Fri  6) Sat  7) Sun")
        when (readNextInt("Day (1-7): ")) {
            1 -> return DayOfWeek.MONDAY
            2 -> return DayOfWeek.TUESDAY
            3 -> return DayOfWeek.WEDNESDAY
            4 -> return DayOfWeek.THURSDAY
            5 -> return DayOfWeek.FRIDAY
            6 -> return DayOfWeek.SATURDAY
            7 -> return DayOfWeek.SUNDAY
            else -> println("Invalid day. Please enter a number between 1 and 7.")
        }
    }
}