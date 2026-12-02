package equipo.recetario.saborio

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AutenticacionInstrumentedTest {

    @Test
    fun instrumentationTargetsTheApplication() {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("equipo.recetario.saborio", targetContext.packageName)
    }
}
