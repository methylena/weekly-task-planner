package model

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
