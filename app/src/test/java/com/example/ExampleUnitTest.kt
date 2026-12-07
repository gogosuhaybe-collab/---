package com.example

import com.example.model.DrawingCatalog
import com.example.model.HandSeal
import com.example.model.JutsuCatalog
import com.example.ui.components.ShurikenEyeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogs_and_styles_are_complete() {
        assertEquals(12, HandSeal.entries.size)
        assertEquals(5, ShurikenEyeStyle.entries.size)
        assertTrue(JutsuCatalog.allMoves.size >= 12)
        assertEquals(6, DrawingCatalog.allCharacters.size)
        DrawingCatalog.allCharacters.forEach { tutorial ->
            assertEquals(6, tutorial.steps.size)
            assertTrue(tutorial.steps.all { it.guides.isNotEmpty() })
        }
    }
}
