package model

/**
 * A project that groups tasks.
 *
 * @property projectId The unique ID of the project. ProjectService sets it.
 * @property name The name of the project.
 * @property description More details about the project.
 * @property isActive `true` when the project is ready to go (it has tasks and all of them are complete).
 * @property projectType "chore" or "work".
 */
data class Project(
    var projectId: Int = 0,
    var name: String = "",
    var description: String = "",
    var isActive: Boolean = false,
    var projectType: String = "work",
) {
    override fun toString(): String {
        val state = if (isActive) "READY TO GO" else "in progress"
        return "$projectId: $name | $description | $projectType | $state"
    }
}
