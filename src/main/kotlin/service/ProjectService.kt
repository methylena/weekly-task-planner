package service

import model.Project
import persistence.Serializer

/**
 * This class manages the list of projects and provides functionality for adding, updating, deleting,
 * searching and filtering projects. It uses a [Serializer] to load and store the projects.
 *
 * @property serializer A serializer instance for reading and writing the projects.
 * @constructor Initializes the ProjectService with the specified [serializerType].
 */
class ProjectService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType

    private var projects = ArrayList<Project>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds a new [Project] to the list. A new project is never ready to go.
     *
     * @param project The [Project] to be added.
     */
    fun addProject(project: Project) {
        project.projectId = getId()
        project.isActive = false
        projects.add(project)
    }

    /**
     * @return All projects in the order they were added.
     */
    fun getAllProjects(): List<Project> = projects

    /**
     * @param id The ID of the project to find.
     * @return The [Project] with this ID, or `null` if there is no such project.
     */
    fun findProject(id: Int): Project? = projects.find { it.projectId == id }

    /**
     * Replaces the project with this ID by [updated]. The project keeps its ID and its ready-to-go state.
     *
     * @param id The ID of the project to update.
     * @param updated The new values for the project.
     * @return `true` if the project was updated, `false` if there is no project with this ID.
     */
    fun updateProject(
        id: Int,
        updated: Project,
    ): Boolean {
        val index = projects.indexOfFirst { it.projectId == id }
        if (index == -1) return false
        updated.projectId = id
        // Update must not make a project ready to go; only the "all tasks complete" rule may do that.
        updated.isActive = projects[index].isActive
        projects[index] = updated
        return true
    }

    /**
     * @param id The ID of the project to delete.
     * @return `true` if the project was deleted, `false` if there is no project with this ID.
     */
    fun deleteProject(id: Int): Boolean = projects.removeIf { it.projectId == id }

    /**
     * @return The number of projects in the list.
     */
    fun numberOfProjects(): Int = projects.size

    /**
     * @param type The project type, "chore" or "work". Upper or lower case does not matter.
     * @return The projects of this type.
     */
    fun getProjectsByType(type: String): List<Project> = projects.filter { it.projectType.equals(type.trim(), ignoreCase = true) }

    /**
     * @return The projects that are ready to go (all their tasks are complete).
     */
    fun getActiveProjects(): List<Project> = projects.filter { it.isActive }

    /**
     * Finds projects whose name or description contains [text]. Upper or lower case does not matter.
     *
     * @param text The text to search for. Part of a word is enough.
     * @return The matching projects, or an empty list.
     */
    fun searchProjects(text: String): List<Project> =
        projects.filter { project ->
            project.name.contains(text, ignoreCase = true) ||
                project.description.contains(text, ignoreCase = true)
        }

    /**
     * Loads the projects from the file of the [serializer].
     */
    fun load() {
        val array = serializer.read(Array<Project>::class.java)
        projects = array.toCollection(ArrayList())
        // Continue numbering after the loaded projects, otherwise new projects reuse old IDs.
        lastId = (projects.maxOfOrNull { it.projectId } ?: -1) + 1
    }

    /**
     * Stores the projects in the file of the [serializer].
     */
    fun store() {
        serializer.write(projects)
    }
}
