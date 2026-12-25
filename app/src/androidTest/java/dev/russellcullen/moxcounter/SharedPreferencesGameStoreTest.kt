package dev.russellcullen.moxcounter

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SharedPreferencesGameStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    @After
    fun clearGame() {
        context.deleteSharedPreferences("game")
    }

    @Test
    fun nothingIsStoredAtFirst() {
        assertNull(SharedPreferencesGameStore(context).load())
    }

    @Test
    fun savedGameIsReadByANewStore() {
        SharedPreferencesGameStore(context).save("first")
        SharedPreferencesGameStore(context).save("second")

        assertEquals("second", SharedPreferencesGameStore(context).load())
    }
}
