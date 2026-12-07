package utils

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ValidationTest {
    @Test
    fun `isValidDay accepts 1 to 7`() {
        assertTrue(isValidDay(1))
        assertTrue(isValidDay(4))
        assertTrue(isValidDay(7))
    }

    @Test
    fun `isValidDay rejects numbers outside 1 to 7`() {
        assertFalse(isValidDay(0))
        assertFalse(isValidDay(8))
        assertFalse(isValidDay(-1))
    }

    @Test
    fun `isValidStatus accepts the three statuses in any case and with spaces`() {
        assertTrue(isValidStatus("not started"))
        assertTrue(isValidStatus("IN PROGRESS"))
        assertTrue(isValidStatus(" complete "))
    }

    @Test
    fun `isValidStatus rejects other text`() {
        assertFalse(isValidStatus("done"))
        assertFalse(isValidStatus("notstarted"))
        assertFalse(isValidStatus(""))
    }

    @Test
    fun `isValidType accepts chore and work only`() {
        assertTrue(isValidType("chore"))
        assertTrue(isValidType("Work"))
        assertFalse(isValidType("hobby"))
        assertFalse(isValidType(""))
    }

    @Test
    fun `isValidPoints accepts 1 to 100`() {
        assertTrue(isValidPoints(1))
        assertTrue(isValidPoints(100))
        assertFalse(isValidPoints(0))
        assertFalse(isValidPoints(101))
    }
}
