package persistence

import tools.jackson.databind.SerializationFeature

/**
 * Saves objects to a file and reads them back. [JSONSerializer] and [XMLSerializer] implement it.
 */
interface Serializer {
    /**
     * @param obj The object to write to the file, for example a list of tasks.
     */
    fun write(obj: Any?)

    /**
     * @param classType The type to read, for example `Array<Task>::class.java`.
     * @return The object read from the file.
     */
    fun <T> read(classType: Class<T>): T
}
