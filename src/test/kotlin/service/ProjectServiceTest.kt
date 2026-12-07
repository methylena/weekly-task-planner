package service

import model.Project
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

class ProjectServiceTest {
    private lateinit var emptyProjectService: ProjectService
    private lateinit var populatedProjectService: ProjectService
    private lateinit var website: Project
    private lateinit var report: Project
    private lateinit var office: Project

    private fun tempFile(extension: String): File = File.createTempFile("projects-test", extension).also { it.deleteOnExit() }

    @BeforeEach
    fun setUp() {
        website = Project(0, "Website redesign", "New company site", false, "work")
        report = Project(0, "Quarterly report", "Q4 numbers", false, "work")
        office = Project(0, "Office tidy-up", "Clean the shared desk", false, "chore")

        emptyProjectService = ProjectService(XMLSerializer(tempFile(".xml")))
        populatedProjectService = ProjectService(XMLSerializer(tempFile(".xml")))
        populatedProjectService.addProject(website)
        populatedProjectService.addProject(report)
        populatedProjectService.addProject(office)
    }

    @Nested
    inner class AddProjects {
        @Test
        fun `addProject increases the number of projects`() {
            assertEquals(0, emptyProjectService.numberOfProjects())
            emptyProjectService.addProject(website)
            assertEquals(1, emptyProjectService.numberOfProjects())
            assertEquals(3, populatedProjectService.numberOfProjects())
        }

        @Test
        fun `addProject gives every project a different id`() {
            val ids = populatedProjectService.getAllProjects().map { it.projectId }
            assertEquals(3, ids.toSet().size)
        }

        @Test
        fun `addProject stores the values it was given`() {
            emptyProjectService.addProject(office)
            val stored = emptyProjectService.findProject(office.projectId)!!
            assertEquals("Office tidy-up", stored.name)
            assertEquals("Clean the shared desk", stored.description)
            assertEquals("chore", stored.projectType)
        }

        @Test
        fun `a new project is never active, even if isActive was set to true`() {
            val project = Project(0, "Already done?", "Should not be ready", true, "work")
            emptyProjectService.addProject(project)
            assertFalse(emptyProjectService.findProject(project.projectId)!!.isActive)
        }
    }

    @Nested
    inner class FindProjects {
        @Test
        fun `findProject returns the project with that id`() {
            assertEquals(report, populatedProjectService.findProject(report.projectId))
        }

        @Test
        fun `findProject returns null for an id that does not exist`() {
            assertNull(populatedProjectService.findProject(99))
            assertNull(emptyProjectService.findProject(0))
        }
    }

    @Nested
    inner class UpdateProjects {
        @Test
        fun `updateProject changes the fields of an existing project and keeps its id`() {
            val id = website.projectId
            val updated = Project(999, "Website v2", "Second version", false, "chore")

            assertTrue(populatedProjectService.updateProject(id, updated))

            val stored = populatedProjectService.findProject(id)!!
            assertEquals(id, stored.projectId)
            assertEquals("Website v2", stored.name)
            assertEquals("Second version", stored.description)
            assertEquals("chore", stored.projectType)
            assertEquals(3, populatedProjectService.numberOfProjects())
        }

        @Test
        fun `updateProject cannot make a project active`() {
            val id = website.projectId
            populatedProjectService.updateProject(id, Project(0, "Website", "Trying to cheat", true, "work"))
            assertFalse(populatedProjectService.findProject(id)!!.isActive)
        }

        @Test
        fun `updateProject returns false for a project that does not exist`() {
            assertFalse(populatedProjectService.updateProject(99, Project(name = "Ghost")))
            assertFalse(emptyProjectService.updateProject(0, Project(name = "Ghost")))
        }
    }

    @Nested
    inner class DeleteProjects {
        @Test
        fun `deleteProject removes only that project`() {
            assertTrue(populatedProjectService.deleteProject(website.projectId))
            assertEquals(2, populatedProjectService.numberOfProjects())
            assertNull(populatedProjectService.findProject(website.projectId))
            assertNotNull(populatedProjectService.findProject(office.projectId))
        }

        @Test
        fun `deleteProject returns false for a project that does not exist`() {
            assertFalse(populatedProjectService.deleteProject(99))
            assertFalse(emptyProjectService.deleteProject(0))
            assertEquals(3, populatedProjectService.numberOfProjects())
        }
    }

    @Nested
    inner class SearchMethods {
        @Test
        fun `searchProjects finds text in the name`() {
            assertEquals(listOf(website), populatedProjectService.searchProjects("Website"))
        }

        @Test
        fun `searchProjects finds text in the description`() {
            assertEquals(listOf(report), populatedProjectService.searchProjects("numbers"))
        }

        @Test
        fun `searchProjects is case insensitive`() {
            assertEquals(listOf(office), populatedProjectService.searchProjects("OFFICE"))
        }

        @Test
        fun `searchProjects finds a partial match`() {
            assertEquals(listOf(report), populatedProjectService.searchProjects("arter"))
        }

        @Test
        fun `searchProjects returns every match`() {
            // "re" is in "redesign", "report" and "shared"
            assertEquals(listOf(website, report, office), populatedProjectService.searchProjects("re"))
        }

        @Test
        fun `searchProjects returns an empty list when nothing matches`() {
            assertTrue(populatedProjectService.searchProjects("xyz").isEmpty())
        }

        @Test
        fun `searchProjects returns an empty list for an empty service`() {
            assertTrue(emptyProjectService.searchProjects("Website").isEmpty())
        }

        @Test
        fun `getProjectsByType returns only projects of that type`() {
            assertEquals(listOf(website, report), populatedProjectService.getProjectsByType("work"))
            assertEquals(listOf(office), populatedProjectService.getProjectsByType("chore"))
        }

        @Test
        fun `getProjectsByType is case insensitive`() {
            assertEquals(listOf(office), populatedProjectService.getProjectsByType("CHORE"))
        }

        @Test
        fun `getProjectsByType returns an empty list for an empty service`() {
            assertTrue(emptyProjectService.getProjectsByType("work").isEmpty())
        }

        @Test
        fun `getActiveProjects returns an empty list when no project is ready`() {
            assertTrue(populatedProjectService.getActiveProjects().isEmpty())
            assertTrue(emptyProjectService.getActiveProjects().isEmpty())
        }

        @Test
        fun `getActiveProjects returns only ready projects`() {
            // In the app only TaskProjectService.activateProject sets this; here we set it to test the filter.
            report.isActive = true
            assertEquals(listOf(report), populatedProjectService.getActiveProjects())
        }
    }

    @Nested
    inner class Persistence {
        @Test
        fun `projects saved to JSON load back unchanged and new ids do not repeat`() {
            val file = tempFile(".json")
            val storing = ProjectService(JSONSerializer(file))
            storing.addProject(website)
            storing.addProject(office)
            storing.store()

            val loading = ProjectService(JSONSerializer(file))
            loading.load()
            assertEquals(storing.getAllProjects(), loading.getAllProjects())

            loading.addProject(Project(name = "New after load"))
            assertEquals(
                3,
                loading
                    .getAllProjects()
                    .map { it.projectId }
                    .toSet()
                    .size,
            )
        }
    }
}
