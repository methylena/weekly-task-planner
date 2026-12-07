package service

import model.Task
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File

class TaskServiceTest {
    private lateinit var emptyTaskService: TaskService
    private lateinit var populatedTaskService: TaskService
    private lateinit var mondayTask: Task
    private lateinit var wednesdayTask: Task
    private lateinit var fridayTask: Task

    private fun tempFile(extension: String): File = File.createTempFile("tasks-test", extension).also { it.deleteOnExit() }

    @BeforeEach
    fun setUp() {
        mondayTask = Task(0, 1, "Write planning document", "Scope and timeline", "not started", 20)
        wednesdayTask = Task(0, 3, "Design homepage", "Figma frames", "in progress", 30)
        fridayTask = Task(0, 5, "Clear the desk", "Recycle old papers", "not started", 5)

        emptyTaskService = TaskService(XMLSerializer(tempFile(".xml")))
        populatedTaskService = TaskService(XMLSerializer(tempFile(".xml")))
        // Added out of day order on purpose: getAllTasks must sort them.
        populatedTaskService.addTask(wednesdayTask)
        populatedTaskService.addTask(mondayTask)
        populatedTaskService.addTask(fridayTask)
    }

    @Nested
    inner class AddTasks {
        @Test
        fun `addTask increases the number of tasks`() {
            assertEquals(0, emptyTaskService.numberOfTasks())
            emptyTaskService.addTask(mondayTask)
            assertEquals(1, emptyTaskService.numberOfTasks())
            assertEquals(3, populatedTaskService.numberOfTasks())
        }

        @Test
        fun `addTask gives every task a different id`() {
            val ids = populatedTaskService.getAllTasks().map { it.taskId }
            assertEquals(3, ids.toSet().size)
        }

        @Test
        fun `addTask stores the values it was given`() {
            emptyTaskService.addTask(mondayTask)
            val stored = emptyTaskService.findTask(mondayTask.taskId)!!
            assertEquals("Write planning document", stored.title)
            assertEquals("Scope and timeline", stored.description)
            assertEquals(1, stored.dayOfWeek)
            assertEquals("not started", stored.status)
            assertEquals(20, stored.defaultPoints)
        }
    }

    @Nested
    inner class FindTasks {
        @Test
        fun `findTask returns the task with that id`() {
            assertEquals(fridayTask, populatedTaskService.findTask(fridayTask.taskId))
        }

        @Test
        fun `findTask returns null for an id that does not exist`() {
            assertNull(populatedTaskService.findTask(99))
            assertNull(emptyTaskService.findTask(0))
        }
    }

    @Nested
    inner class UpdateTasks {
        @Test
        fun `updateTask changes the fields of an existing task and keeps its id`() {
            val id = mondayTask.taskId
            val updated = Task(999, 2, "New title", "New description", "complete", 50)

            assertTrue(populatedTaskService.updateTask(id, updated))

            val stored = populatedTaskService.findTask(id)!!
            assertEquals(id, stored.taskId)
            assertEquals(2, stored.dayOfWeek)
            assertEquals("New title", stored.title)
            assertEquals("New description", stored.description)
            assertEquals("complete", stored.status)
            assertEquals(50, stored.defaultPoints)
            assertEquals(3, populatedTaskService.numberOfTasks())
        }

        @Test
        fun `updateTask returns false for a task that does not exist`() {
            assertFalse(populatedTaskService.updateTask(99, Task(title = "Ghost")))
            assertFalse(emptyTaskService.updateTask(0, Task(title = "Ghost")))
        }
    }

    @Nested
    inner class DeleteTasks {
        @Test
        fun `deleteTask removes only that task`() {
            assertTrue(populatedTaskService.deleteTask(mondayTask.taskId))
            assertEquals(2, populatedTaskService.numberOfTasks())
            assertNull(populatedTaskService.findTask(mondayTask.taskId))
            assertNotNull(populatedTaskService.findTask(fridayTask.taskId))
        }

        @Test
        fun `deleteTask returns false for a task that does not exist`() {
            assertFalse(populatedTaskService.deleteTask(99))
            assertFalse(emptyTaskService.deleteTask(0))
            assertEquals(3, populatedTaskService.numberOfTasks())
        }
    }

    @Nested
    inner class ListingTasks {
        @Test
        fun `getAllTasks returns tasks sorted by day of week`() {
            val days = populatedTaskService.getAllTasks().map { it.dayOfWeek }
            assertEquals(listOf(1, 3, 5), days)
        }

        @Test
        fun `getAllTasks returns an empty list for an empty service`() {
            assertTrue(emptyTaskService.getAllTasks().isEmpty())
        }

        @Test
        fun `getTasksByDay returns only the tasks of that day`() {
            assertEquals(listOf(wednesdayTask), populatedTaskService.getTasksByDay(3))
            assertTrue(populatedTaskService.getTasksByDay(7).isEmpty())
        }

        @Test
        fun `getUnfinishedTasks leaves out complete tasks`() {
            populatedTaskService.completeTask(wednesdayTask.taskId)
            assertEquals(listOf(mondayTask, fridayTask), populatedTaskService.getUnfinishedTasks())
        }

        @Test
        fun `getUnfinishedTasks returns an empty list for an empty service`() {
            assertTrue(emptyTaskService.getUnfinishedTasks().isEmpty())
        }
    }

    @Nested
    inner class CountingTasks {
        @Test
        fun `no task is completed at the start`() {
            assertEquals(0, populatedTaskService.numberOfCompletedTasks())
            assertEquals(3, populatedTaskService.numberOfIncompleteTasks())
        }

        @Test
        fun `completing a task moves it from incomplete to completed`() {
            populatedTaskService.completeTask(wednesdayTask.taskId)
            assertEquals(1, populatedTaskService.numberOfCompletedTasks())
            assertEquals(2, populatedTaskService.numberOfIncompleteTasks())
        }

        @Test
        fun `counts are 0 for an empty service`() {
            assertEquals(0, emptyTaskService.numberOfCompletedTasks())
            assertEquals(0, emptyTaskService.numberOfIncompleteTasks())
        }
    }

    @Nested
    inner class SearchMethods {
        @Test
        fun `searchTasks finds text in the title`() {
            assertEquals(listOf(wednesdayTask), populatedTaskService.searchTasks("homepage"))
        }

        @Test
        fun `searchTasks finds text in the description`() {
            assertEquals(listOf(wednesdayTask), populatedTaskService.searchTasks("Figma"))
        }

        @Test
        fun `searchTasks is case insensitive`() {
            assertEquals(listOf(mondayTask), populatedTaskService.searchTasks("WRITE"))
        }

        @Test
        fun `searchTasks finds a partial match`() {
            assertEquals(listOf(fridayTask), populatedTaskService.searchTasks("pap"))
        }

        @Test
        fun `searchTasks returns every match sorted by day`() {
            // "de" is in "Design homepage" and in "Clear the desk"
            assertEquals(listOf(wednesdayTask, fridayTask), populatedTaskService.searchTasks("de"))
        }

        @Test
        fun `searchTasks returns an empty list when nothing matches`() {
            assertTrue(populatedTaskService.searchTasks("xyz").isEmpty())
        }

        @Test
        fun `searchTasks returns an empty list for an empty service`() {
            assertTrue(emptyTaskService.searchTasks("Write").isEmpty())
        }

        @Test
        fun `getTasksByStatus returns only tasks with that status`() {
            assertEquals(listOf(mondayTask, fridayTask), populatedTaskService.getTasksByStatus("not started"))
        }

        @Test
        fun `getTasksByStatus is case insensitive`() {
            assertEquals(listOf(wednesdayTask), populatedTaskService.getTasksByStatus("IN PROGRESS"))
        }

        @Test
        fun `getTasksByStatus returns an empty list when no task has that status`() {
            assertTrue(populatedTaskService.getTasksByStatus("complete").isEmpty())
        }

        @Test
        fun `getTasksByStatus returns an empty list for an empty service`() {
            assertTrue(emptyTaskService.getTasksByStatus("not started").isEmpty())
        }
    }

    @Nested
    inner class CompleteTasks {
        @Test
        fun `completeTask marks an open task as complete`() {
            assertTrue(populatedTaskService.completeTask(mondayTask.taskId))
            assertEquals("complete", populatedTaskService.findTask(mondayTask.taskId)!!.status)
        }

        @Test
        fun `completeTask returns false when the task is already complete`() {
            populatedTaskService.completeTask(mondayTask.taskId)
            assertFalse(populatedTaskService.completeTask(mondayTask.taskId))
        }

        @Test
        fun `completeTask returns false for a task that does not exist`() {
            assertFalse(populatedTaskService.completeTask(99))
        }
    }

    @Nested
    inner class Persistence {
        @Test
        fun `tasks saved to JSON load back unchanged and new ids do not repeat`() {
            val file = tempFile(".json")
            val storing = TaskService(JSONSerializer(file))
            storing.addTask(mondayTask)
            storing.addTask(fridayTask)
            storing.store()

            val loading = TaskService(JSONSerializer(file))
            loading.load()
            assertEquals(storing.getAllTasks(), loading.getAllTasks())

            loading.addTask(Task(title = "New after load"))
            assertEquals(
                3,
                loading
                    .getAllTasks()
                    .map { it.taskId }
                    .toSet()
                    .size,
            )
        }
    }
}
