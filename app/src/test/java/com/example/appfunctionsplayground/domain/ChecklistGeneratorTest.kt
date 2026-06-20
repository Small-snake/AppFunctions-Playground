package com.example.appfunctionsplayground.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChecklistGeneratorTest {
    @Test
    fun generate_returnsChecklistItemsFromBulletsAndSentences() {
        val notes = listOf(
            ChecklistSource(
                title = "AppFunctions setup",
                content = """
                    - Add AppFunctions dependencies
                    - Enable KSP
                    Write KDoc that explains parameters.
                """.trimIndent()
            )
        )

        val result = ChecklistGenerator().generate("AppFunctions", notes)

        assertEquals("Checklist for AppFunctions", result.title)
        assertEquals(
            listOf(
                "Add AppFunctions dependencies",
                "Enable KSP",
                "Write KDoc that explains parameters"
            ),
            result.items
        )
    }

    @Test
    fun generate_returnsEmptyChecklistWhenNoRelevantContentExists() {
        val result = ChecklistGenerator().generate("travel", emptyList())

        assertEquals("Checklist for travel", result.title)
        assertTrue(result.items.isEmpty())
    }
}
