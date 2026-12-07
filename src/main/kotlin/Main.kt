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
            4 -> runReportMenu()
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
         > |   4) Reports                   |
         > ----------------------------------
         > |   20) Save all data            |
         > |   21) Load all data            |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"),
    )
    return readNextInt("==>> ")
}

// ---------------- TASKS ----------------

fun runTaskMenu() {
    var input: Int
    do {
        input =
            readNextInt(
                """
            > -------- TASKS --------
            > |  1) Add a task       |
            > |  2) List all tasks   |
            > |  3) Tasks by day     |
            > |  4) Update a task    |
            > |  5) Delete a task    |
            > |  6) Search tasks     |
            > |  7) Tasks by status  |
            > |  0) Back             |
            > -----------------------
            > ==>> """.trimMargin(">"),
            )
        when (input) {
            1 -> {
                addTask()
            }

            2 -> {
                printList(taskService.getAllTasks())
            }

            3 -> {
                printList(taskService.getTasksByDay(readValidDay("Day (1=Mon ... 7=Sun): ")))
            }

            4 -> {
                updateTask()
            }

            5 -> {
                deleteTask()
            }

            6 -> {
                printList(taskService.searchTasks(readNextLine("Search for: ")))
            }

            7 -> {
                printList(taskService.getTasksByStatus(readValidStatus("Status (not started / in progress / complete): ")))
            }

            0 -> {}

            else -> {
                println("Invalid Option")
            }
        }
    } while (input != 0)
}

fun addTask() {
    val task = readTaskFields()
    taskService.addTask(task)
    println("Task added: $task")
}

fun updateTask() {
    val id = readTaskId()
    if (taskService.findTask(id) == null) {
        println("No task with ID $id")
        return
    }
    if (taskService.updateTask(id, readTaskFields())) {
        println("Task updated: ${taskService.findTask(id)}")
    }
}

fun deleteTask() {
    val id = readTaskId()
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
        input =
            readNextInt(
                """
            > -------- PROJECTS --------
            > |  1) Add a project       |
            > |  2) List all projects   |
            > |  3) Update a project    |
            > |  4) Delete a project    |
            > |  5) Mark ready to go    |
            > |  6) Search projects     |
            > |  7) Projects by type    |
            > |  8) Ready to go list    |
            > |  0) Back                |
            > --------------------------
            > ==>> """.trimMargin(">"),
            )
        when (input) {
            1 -> {
                addProject()
            }

            2 -> {
                printList(projectService.getAllProjects())
            }

            3 -> {
                updateProject()
            }

            4 -> {
                deleteProject()
            }

            5 -> {
                activateProject()
            }

            6 -> {
                printList(projectService.searchProjects(readNextLine("Search for: ")))
            }

            7 -> {
                printList(projectService.getProjectsByType(readValidType("Type (chore / work): ")))
            }

            8 -> {
                printList(projectService.getActiveProjects())
            }

            0 -> {}

            else -> {
                println("Invalid Option")
            }
        }
    } while (input != 0)
}

fun addProject() {
    val project = readProjectFields()
    projectService.addProject(project)
    println("Project added: $project")
}

fun updateProject() {
    val id = readProjectId()
    if (projectService.findProject(id) == null) {
        println("No project with ID $id")
        return
    }
    if (projectService.updateProject(id, readProjectFields())) {
        println("Project updated: ${projectService.findProject(id)}")
    }
}

fun deleteProject() {
    val id = readProjectId()
    if (linkService.deleteProject(id)) {
        println("Project $id deleted")
    } else {
        println("No project with ID $id")
    }
}

fun activateProject() {
    val id = readProjectId()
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
        input =
            readNextInt(
                """
            > ------------- ASSIGN -------------
            > |  1) Assign a task to a project  |
            > |  2) Unassign a task             |
            > |  3) Tasks of a project          |
            > |  4) Projects of a task          |
            > |  5) Complete a task             |
            > |  0) Back                        |
            > ----------------------------------
            > ==>> """.trimMargin(">"),
            )
        when (input) {
            1 -> {
                assignTask()
            }

            2 -> {
                unassignTask()
            }

            3 -> {
                printList(linkService.tasksOfProject(readProjectId()))
            }

            4 -> {
                printList(linkService.projectsOfTask(readTaskId()))
            }

            5 -> {
                completeTask()
            }

            0 -> {}

            else -> {
                println("Invalid Option")
            }
        }
    } while (input != 0)
}

fun assignTask() {
    val taskId = readTaskId()
    val projectId = readProjectId()
    if (linkService.assign(taskId, projectId)) {
        println("Task $taskId assigned to project $projectId")
    } else {
        println("Not assigned: check that both IDs exist and the task is not already in this project")
    }
}

fun unassignTask() {
    val taskId = readTaskId()
    val projectId = readProjectId()
    if (linkService.unassign(taskId, projectId)) {
        println("Task $taskId removed from project $projectId")
    } else {
        println("This task is not in this project")
    }
}

fun completeTask() {
    val taskId = readTaskId()
    val day = readValidDay("Day completed (1=Mon ... 7=Sun): ")
    val points = linkService.completeTask(taskId, day)
    if (points == null) {
        println("No task with this ID, or it is already complete")
    } else {
        println("Task $taskId complete on ${dayName(day)}: $points points earned")
    }
}

// ---------------- REPORTS ----------------

fun runReportMenu() {
    var input: Int
    do {
        input =
            readNextInt(
                """
            > ----------- REPORTS -----------
            > |  1) Weekly plan              |
            > |  2) Points per project       |
            > |  3) Project progress         |
            > |  4) Unfinished tasks         |
            > |  5) Task report              |
            > |  6) Projects with tasks      |
            > |  0) Back                     |
            > -------------------------------
            > ==>> """.trimMargin(">"),
            )
        when (input) {
            1 -> {
                weeklyPlanReport()
            }

            2 -> {
                pointsReport()
            }

            3 -> {
                progressReport()
            }

            4 -> {
                printList(taskService.getUnfinishedTasks())
            }

            5 -> {
                taskReport()
            }

            6 -> {
                projectsWithTasksReport()
            }

            0 -> {}

            else -> {
                println("Invalid Option")
            }
        }
    } while (input != 0)
}

fun taskReport() {
    println(
        """
        > -------------------------
        > TASK REPORT
        > -------------------------
        > Total Tasks:       ${taskService.numberOfTasks()}
        > Completed Tasks:   ${taskService.numberOfCompletedTasks()}
        > Incomplete Tasks:  ${taskService.numberOfIncompleteTasks()}
        > -------------------------""".trimMargin(">"),
    )
}

fun projectsWithTasksReport() {
    if (projectService.numberOfProjects() == 0) {
        println("No projects yet")
        return
    }
    for (project in projectService.getAllProjects()) {
        println(project.name)
        val tasks = linkService.tasksOfProject(project.projectId)
        if (tasks.isEmpty()) println("    (no tasks)")
        for (task in tasks) {
            println("    - ${task.title}")
        }
    }
}

fun weeklyPlanReport() {
    for (day in 1..7) {
        println(dayName(day) + ":")
        val tasks = taskService.getTasksByDay(day)
        if (tasks.isEmpty()) println("   (free)")
        for (task in tasks) {
            // joinToString glues the project names into one line: "Website, Report"
            var projectNames = linkService.projectsOfTask(task.taskId).joinToString(", ") { it.name }
            if (projectNames == "") projectNames = "no project"
            println("   [${task.status}] ${task.title} -> $projectNames")
        }
    }
}

fun pointsReport() {
    if (projectService.numberOfProjects() == 0) {
        println("No projects yet")
        return
    }
    for (project in projectService.getAllProjects()) {
        println("${project.name}: ${linkService.pointsForProject(project.projectId)} pts")
    }
    println("TOTAL this week: ${linkService.totalPoints()} pts")
}

fun progressReport() {
    if (projectService.numberOfProjects() == 0) {
        println("No projects yet")
        return
    }
    for (project in projectService.getAllProjects()) {
        val percent = linkService.progressPercent(project.projectId)
        // One # for every 10%, dots for the rest: 50% -> #####.....
        val bar = "#".repeat(percent / 10) + ".".repeat(10 - percent / 10)
        var note = ""
        if (project.isActive) {
            note = "READY TO GO"
        } else if (linkService.canActivate(project.projectId)) {
            note = "can be marked ready"
        }
        println("${project.name}: [$bar] $percent% $note")
    }
}

// ---------------- SAVE / LOAD ----------------

fun save() {
    try {
        taskService.store()
        projectService.store()
        linkService.store()
        println(
            "Saved ${taskService.numberOfTasks()} tasks, ${projectService.numberOfProjects()} projects and ${linkService.numberOfLinks()} links",
        )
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
        println(
            "Loaded ${taskService.numberOfTasks()} tasks, ${projectService.numberOfProjects()} projects and ${linkService.numberOfLinks()} links",
        )
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

// ---------------- HELPERS ----------------

// Shows a short list of tasks first, so the user does not have to remember IDs.
fun readTaskId(): Int {
    val tasks = taskService.getAllTasks()
    if (tasks.isEmpty()) {
        println("(no tasks yet)")
    } else {
        println("Tasks:")
        for (task in tasks) {
            println("   ${task.taskId}: ${task.title} (${dayName(task.dayOfWeek)})")
        }
    }
    return readNextInt("Task ID: ")
}

// Shows a short list of projects first, so the user does not have to remember IDs.
fun readProjectId(): Int {
    val projects = projectService.getAllProjects()
    if (projects.isEmpty()) {
        println("(no projects yet)")
    } else {
        println("Projects:")
        for (project in projects) {
            println("   ${project.projectId}: ${project.name}")
        }
    }
    return readNextInt("Project ID: ")
}

fun printList(items: List<Any>) {
    if (items.isEmpty()) {
        println("Nothing found")
    } else {
        items.forEach { println(it) }
    }
}
