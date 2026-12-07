package service

import model.Project
import persistence.Serializer

class ProjectService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType

    private var projects = ArrayList<Project>()
    private var lastId = 0

    private fun getId(): Int = lastId++

// creates project
    fun addProject(project: Project) {
        project.projectId = getId()
        project.isActive = false
        projects.add(project)
    }

// lists all the projects
    fun getAllProjects(): List<Project> = projects

    fun findProject(id: Int): Project? = projects.find { it.projectId == id }
// looks by id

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

    fun deleteProject(id: Int): Boolean = projects.removeIf { it.projectId == id }

    fun numberOfProjects(): Int = projects.size

    fun getProjectsByType(type: String): List<Project> = projects.filter { it.projectType.equals(type.trim(), ignoreCase = true) }

    fun getActiveProjects(): List<Project> = projects.filter { it.isActive }

    fun searchProjects(text: String): List<Project> =
        projects.filter { project ->
            project.name.contains(text, ignoreCase = true) ||
                project.description.contains(text, ignoreCase = true)
        }

    fun load() {
        val array = serializer.read(Array<Project>::class.java)
        projects = array.toCollection(ArrayList())
        // Continue numbering after the loaded projects, otherwise new projects reuse old IDs.
        lastId = (projects.maxOfOrNull { it.projectId } ?: -1) + 1
    }

    fun store() {
        serializer.write(projects)
    }
}
