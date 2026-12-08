package com.moneyprinterturbo.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectNameTest {
    @Test
    fun `blank name is invalid`() {
        assertNull(ProjectName.validate("   "))
    }

    @Test
    fun `valid name is trimmed`() {
        assertEquals("Viaje a la playa", ProjectName.validate("  Viaje a la playa  "))
    }

    @Test
    fun `name longer than maximum is invalid`() {
        assertNull(ProjectName.validate("a".repeat(ProjectName.MAX_LENGTH + 1)))
    }
}
