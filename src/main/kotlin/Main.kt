import io.github.oshai.kotlinlogging.KotlinLogging
import model.Project
import model.Task
import model.dayName
import persistence.JSONSerializer
import service.ProjectService
import service.TaskProjectService
import service.TaskService
import utils.readNextInt
import utils.readNextLine
import utils.readValidDay
import utils.readValidPoints
import utils.readValidStatus
import utils.readValidType
import java.io.File

val taskService = TaskService(JSONSerializer(File("tasks.json")))
val projectService = ProjectService(JSONSerializer(File("projects.json")))
val linkService = TaskProjectService(JSONSerializer(File("links.json")), taskService, projectService)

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
            1 -> runTaskMenu()
            2 -> runProjectMenu()
            3 -> runAssignMenu()
            20 -> save()
            21 -> load()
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
         > |   1) Tasks                     |
         > |   2) Projects                  |
         > |   3) Assign tasks to projects  |
         > ----------------------------------
         > |   20) Save all data            |
         > |   21) Load all data            |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">")
    )
    return readNextInt("==>> ")
}

// ---------------- TASKS ----------------

fun runTaskMenu() {
    var input: Int
    do {
        input = readNextInt(
            """
            > ------- TASKS -------
            > |  1) Add a task     |
            > |  2) List all tasks |
            > |  3) Tasks by day   |
            > |  4) Update a task  |
            > |  5) Delete a task  |
            > |  0) Back           |
            > ---------------------
            > ==>> """.trimMargin(">")
        )
        when (input) {
            1 -> addTask()
            2 -> printList(taskService.getAllTasks())
            3 -> printList(taskService.getTasksByDay(readValidDay("Day (1=Mon ... 7=Sun): ")))
            4 -> updateTask()
            5 -> deleteTask()
            0 -> {}
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addTask() {
    val task = readTaskFields()
    taskService.addTask(task)
    println("Task added: $task")
}

fun updateTask() {
    val id = readNextInt("Enter Task ID: ")
    if (taskService.findTask(id) == null) {
        println("No task with ID $id")
        return
    }
    if (taskService.updateTask(id, readTaskFields())) {
        println("Task updated: ${taskService.findTask(id)}")
    }
}

fun deleteTask() {
    val id = readNextInt("Enter Task ID: ")
    // linkService removes the task from every project too
    if (linkService.deleteTask(id)) {
        println("Task $id deleted")
    } else {
        println("No task with ID $id")
    }
}

fun readTaskFields(): Task {
    val day = readValidDay("Day (1=Mon ... 7=Sun): ")
    val title = readNextLine("Title: ")
    val description = readNextLine("Description: ")
    val status = readValidStatus("Status (not started / in progress / complete): ")
    val points = readValidPoints("Default points (1-100): ")
    return Task(0, day, title, description, status, points)
}

// ---------------- PROJECTS ----------------

fun runProjectMenu() {
    var input: Int
    do {
        input = readNextInt(
            """
            > -------- PROJECTS --------
            > |  1) Add a project       |
            > |  2) List all projects   |
            > |  3) Update a project    |
            > |  4) Delete a project    |
            > |  5) Mark ready to go    |
            > |  0) Back                |
            > --------------------------
            > ==>> """.trimMargin(">")
        )
        when (input) {
            1 -> addProject()
            2 -> printList(projectService.getAllProjects())
            3 -> updateProject()
            4 -> deleteProject()
            5 -> activateProject()
            0 -> {}
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addProject() {
    val project = readProjectFields()
    projectService.addProject(project)
    println("Project added: $project")
}

fun updateProject() {
    val id = readNextInt("Enter Project ID: ")
    if (projectService.findProject(id) == null) {
        println("No project with ID $id")
        return
    }
    if (projectService.updateProject(id, readProjectFields())) {
        println("Project updated: ${projectService.findProject(id)}")
    }
}

fun deleteProject() {
    val id = readNextInt("Enter Project ID: ")
    if (linkService.deleteProject(id)) {
        println("Project $id deleted")
    } else {
        println("No project with ID $id")
    }
}

fun activateProject() {
    val id = readNextInt("Enter Project ID: ")
    if (projectService.findProject(id) == null) {
        println("No project with ID $id")
    } else if (linkService.activateProject(id)) {
        println("Project $id is READY TO GO")
    } else {
        println("Not allowed: the project needs tasks, and all of them must be complete")
    }
}

fun readProjectFields(): Project {
    val name = readNextLine("Name: ")
    val description = readNextLine("Description: ")
    val type = readValidType("Type (chore / work): ")
    return Project(0, name, description, false, type)
}

// ---------------- ASSIGN (many-to-many) ----------------

fun runAssignMenu() {
    var input: Int
    do {
        input = readNextInt(
            """
            > ------------- ASSIGN -------------
            > |  1) Assign a task to a project  |
            > |  2) Unassign a task             |
            > |  3) Tasks of a project          |
            > |  4) Projects of a task          |
            > |  5) Complete a task             |
            > |  0) Back                        |
            > ----------------------------------
            > ==>> """.trimMargin(">")
        )
        when (input) {
            1 -> assignTask()
            2 -> unassignTask()
            3 -> printList(linkService.tasksOfProject(readNextInt("Project ID: ")))
            4 -> printList(linkService.projectsOfTask(readNextInt("Task ID: ")))
            5 -> completeTask()
            0 -> {}
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun assignTask() {
    val taskId = readNextInt("Task ID: ")
    val projectId = readNextInt("Project ID: ")
    if (linkService.assign(taskId, projectId)) {
        println("Task $taskId assigned to project $projectId")
    } else {
        println("Not assigned: check that both IDs exist and the task is not already in this project")
    }
}

fun unassignTask() {
    val taskId = readNextInt("Task ID: ")
    val projectId = readNextInt("Project ID: ")
    if (linkService.unassign(taskId, projectId)) {
        println("Task $taskId removed from project $projectId")
    } else {
        println("This task is not in this project")
    }
}

fun completeTask() {
    val taskId = readNextInt("Task ID: ")
    val day = readValidDay("Day completed (1=Mon ... 7=Sun): ")
    val points = linkService.completeTask(taskId, day)
    if (points == null) {
        println("No task with this ID, or it is already complete")
    } else {
        println("Task $taskId complete on ${dayName(day)}: $points points earned")
    }
}

// ---------------- SAVE / LOAD ----------------

fun save() {
    try {
        taskService.store()
        projectService.store()
        linkService.store()
        println("Saved ${taskService.numberOfTasks()} tasks, ${projectService.numberOfProjects()} projects and ${linkService.numberOfLinks()} links")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        // Tasks and projects first: links point to their IDs.
        taskService.load()
        projectService.load()
        linkService.load()
        println("Loaded ${taskService.numberOfTasks()} tasks, ${projectService.numberOfProjects()} projects and ${linkService.numberOfLinks()} links")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

// ---------------- HELPERS ----------------

fun printList(items: List<Any>) {
    if (items.isEmpty()) {
        println("Nothing found")
    } else {
        items.forEach { println(it) }
    }
}
