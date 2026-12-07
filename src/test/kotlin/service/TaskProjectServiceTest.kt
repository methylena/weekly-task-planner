package service

import model.Project
import model.Task
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File

class TaskProjectServiceTest {
    private lateinit var taskService: TaskService
    private lateinit var projectService: ProjectService
    private lateinit var linkService: TaskProjectService

    private lateinit var planning: Task // Monday, 20 points
    private lateinit var kanban: Task // Tuesday, 10 points
    private lateinit var website: Project
    private lateinit var report: Project
    private lateinit var emptyProject: Project

    private fun tempFile(extension: String): File = File.createTempFile("links-test", extension).also { it.deleteOnExit() }

    @BeforeEach
    fun setUp() {
        taskService = TaskService(XMLSerializer(tempFile(".xml")))
        projectService = ProjectService(XMLSerializer(tempFile(".xml")))
        linkService = TaskProjectService(XMLSerializer(tempFile(".xml")), taskService, projectService)

        planning = Task(0, 1, "Write planning document", "Scope", "not started", 20)
        kanban = Task(0, 2, "Create kanban board", "Columns", "not started", 10)
        taskService.addTask(planning)
        taskService.addTask(kanban)

        website = Project(0, "Website redesign", "New site", false, "work")
        report = Project(0, "Quarterly report", "Q4", false, "work")
        emptyProject = Project(0, "Empty", "No tasks", false, "chore")
        projectService.addProject(website)
        projectService.addProject(report)
        projectService.addProject(emptyProject)
    }

    @Nested
    inner class Points {
        @Test
        fun `full points when completed on the planned day`() {
            assertEquals(10, pointsFor(10, 3, 3))
        }

        @Test
        fun `minus 20 percent for each day late`() {
            assertEquals(8, pointsFor(10, 3, 4))
            assertEquals(6, pointsFor(10, 3, 5))
        }

        @Test
        fun `zero points when 5 or more days late`() {
            assertEquals(0, pointsFor(10, 1, 6))
            assertEquals(0, pointsFor(10, 1, 7))
        }

        @Test
        fun `full points when completed early`() {
            assertEquals(10, pointsFor(10, 5, 2))
        }
    }

    @Nested
    inner class Assign {
        @Test
        fun `assign links an existing task to an existing project`() {
            assertTrue(linkService.assign(planning.taskId, website.projectId))
            assertEquals(listOf(planning), linkService.tasksOfProject(website.projectId))
        }

        @Test
        fun `assign returns false for a task that does not exist`() {
            assertFalse(linkService.assign(99, website.projectId))
            assertEquals(0, linkService.numberOfLinks())
        }

        @Test
        fun `assign returns false for a project that does not exist`() {
            assertFalse(linkService.assign(planning.taskId, 99))
            assertEquals(0, linkService.numberOfLinks())
        }

        @Test
        fun `assigning the same task to the same project twice returns false`() {
            assertTrue(linkService.assign(planning.taskId, website.projectId))
            assertFalse(linkService.assign(planning.taskId, website.projectId))
            assertEquals(1, linkService.numberOfLinks())
        }

        @Test
        fun `one task can belong to two projects`() {
            assertTrue(linkService.assign(planning.taskId, website.projectId))
            assertTrue(linkService.assign(planning.taskId, report.projectId))
            assertEquals(listOf(website, report), linkService.projectsOfTask(planning.taskId))
        }
    }

    @Nested
    inner class Unassign {
        @Test
        fun `unassign removes the link`() {
            linkService.assign(planning.taskId, website.projectId)
            assertTrue(linkService.unassign(planning.taskId, website.projectId))
            assertTrue(linkService.tasksOfProject(website.projectId).isEmpty())
        }

        @Test
        fun `unassign returns false when there is no link`() {
            assertFalse(linkService.unassign(planning.taskId, website.projectId))
        }
    }

    @Nested
    inner class Lists {
        @Test
        fun `getTaskIdsForProject returns the ids of the tasks in that project`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(kanban.taskId, website.projectId)
            linkService.assign(kanban.taskId, report.projectId)

            assertEquals(listOf(planning.taskId, kanban.taskId), linkService.getTaskIdsForProject(website.projectId))
            assertEquals(listOf(kanban.taskId), linkService.getTaskIdsForProject(report.projectId))
        }

        @Test
        fun `getTaskIdsForProject returns an empty list for a project without tasks or an unknown id`() {
            linkService.assign(planning.taskId, website.projectId)

            assertTrue(linkService.getTaskIdsForProject(emptyProject.projectId).isEmpty())
            assertTrue(linkService.getTaskIdsForProject(99).isEmpty())
        }

        @Test
        fun `tasksOfProject and projectsOfTask return the linked items`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(kanban.taskId, website.projectId)
            assertEquals(listOf(planning, kanban), linkService.tasksOfProject(website.projectId))
            assertEquals(listOf(website), linkService.projectsOfTask(kanban.taskId))
        }

        @Test
        fun `lists are empty when nothing is linked`() {
            assertTrue(linkService.tasksOfProject(emptyProject.projectId).isEmpty())
            assertTrue(linkService.projectsOfTask(kanban.taskId).isEmpty())
        }
    }

    @Nested
    inner class CompleteTask {
        @Test
        fun `completeTask marks the task complete and stores points in every link`() {
            linkService.assign(kanban.taskId, website.projectId)
            linkService.assign(kanban.taskId, report.projectId)

            // kanban is planned for Tuesday (2), completed on Wednesday (3): 1 day late = 80%
            assertEquals(8, linkService.completeTask(kanban.taskId, 3))
            assertEquals("complete", taskService.findTask(kanban.taskId)!!.status)
        }

        @Test
        fun `completing a task twice returns null`() {
            linkService.completeTask(planning.taskId, 1)
            assertNull(linkService.completeTask(planning.taskId, 1))
        }

        @Test
        fun `completing a task that does not exist returns null`() {
            assertNull(linkService.completeTask(99, 1))
        }
    }

    @Nested
    inner class ActivateProject {
        @Test
        fun `project cannot be activated while a task is not complete`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(kanban.taskId, website.projectId)
            linkService.completeTask(planning.taskId, 1)

            assertFalse(linkService.activateProject(website.projectId))
            assertFalse(projectService.findProject(website.projectId)!!.isActive)
        }

        @Test
        fun `project is activated when all its tasks are complete`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(kanban.taskId, website.projectId)
            linkService.completeTask(planning.taskId, 1)
            linkService.completeTask(kanban.taskId, 2)

            assertTrue(linkService.activateProject(website.projectId))
            assertTrue(projectService.findProject(website.projectId)!!.isActive)
        }

        @Test
        fun `project without tasks cannot be activated`() {
            assertFalse(linkService.activateProject(emptyProject.projectId))
        }

        @Test
        fun `assigning an unfinished task makes an active project not active again`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.completeTask(planning.taskId, 1)
            linkService.activateProject(website.projectId)

            linkService.assign(kanban.taskId, website.projectId)
            assertFalse(projectService.findProject(website.projectId)!!.isActive)
        }
    }

    @Nested
    inner class DeleteWithLinks {
        @Test
        fun `deleting a task also removes its links`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(planning.taskId, report.projectId)

            assertTrue(linkService.deleteTask(planning.taskId))
            assertTrue(linkService.projectsOfTask(planning.taskId).isEmpty())
            assertTrue(linkService.tasksOfProject(website.projectId).isEmpty())
            assertEquals(0, linkService.numberOfLinks())
        }

        @Test
        fun `deleting a project also removes its links`() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(kanban.taskId, website.projectId)

            assertTrue(linkService.deleteProject(website.projectId))
            assertTrue(linkService.projectsOfTask(planning.taskId).isEmpty())
            assertEquals(0, linkService.numberOfLinks())
        }
    }

    @Nested
    inner class Reports {
        @BeforeEach
        fun assignTasks() {
            linkService.assign(planning.taskId, website.projectId)
            linkService.assign(kanban.taskId, website.projectId)
            linkService.assign(kanban.taskId, report.projectId)
        }

        @Test
        fun `points are 0 before any task is completed`() {
            assertEquals(0, linkService.pointsForProject(website.projectId))
            assertEquals(0, linkService.totalPoints())
        }

        @Test
        fun `pointsForProject adds the points of the project tasks only`() {
            linkService.completeTask(planning.taskId, 1) // on time: 20
            linkService.completeTask(kanban.taskId, 3) // 1 day late: 8

            assertEquals(28, linkService.pointsForProject(website.projectId))
            assertEquals(8, linkService.pointsForProject(report.projectId))
            assertEquals(0, linkService.pointsForProject(emptyProject.projectId))
        }

        @Test
        fun `totalPoints adds the points of every link`() {
            linkService.completeTask(planning.taskId, 1)
            linkService.completeTask(kanban.taskId, 3)

            // kanban is in two projects, so its 8 points count twice: 20 + 8 + 8
            assertEquals(36, linkService.totalPoints())
        }

        @Test
        fun `progress is 0 percent for a project without tasks`() {
            assertEquals(0, linkService.progressPercent(emptyProject.projectId))
        }

        @Test
        fun `progress is 50 percent when one of two tasks is complete`() {
            linkService.completeTask(planning.taskId, 1)
            assertEquals(50, linkService.progressPercent(website.projectId))
        }

        @Test
        fun `progress is 100 percent when all tasks are complete`() {
            linkService.completeTask(planning.taskId, 1)
            linkService.completeTask(kanban.taskId, 2)
            assertEquals(100, linkService.progressPercent(website.projectId))
        }
    }

    @Nested
    inner class Persistence {
        @Test
        fun `links saved to JSON load back unchanged`() {
            val file = tempFile(".json")
            val storing = TaskProjectService(JSONSerializer(file), taskService, projectService)
            storing.assign(planning.taskId, website.projectId)
            storing.assign(kanban.taskId, report.projectId)
            storing.completeTask(planning.taskId, 2)
            storing.store()

            val loading = TaskProjectService(JSONSerializer(file), taskService, projectService)
            loading.load()
            assertEquals(2, loading.numberOfLinks())
            assertEquals(listOf(planning), loading.tasksOfProject(website.projectId))
        }
    }
}
