package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.DrawingCatalog
import com.example.model.HandSeal
import com.example.model.JutsuCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("أكاديمية الشينوبي", appName)
    }

    @Test
    fun `jutsu and drawing catalogs are populated`() {
        assertEquals(12, HandSeal.entries.size)
        assertTrue(JutsuCatalog.allMoves.size >= 12)
        assertEquals(6, DrawingCatalog.allCharacters.size)
        DrawingCatalog.allCharacters.forEach { charTutorial ->
            assertEquals(6, charTutorial.steps.size)
        }
    }
}
