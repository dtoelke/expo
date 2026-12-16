package expo.modules.updates.launcher

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import expo.modules.updates.logging.UpdatesLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class NoDatabaseLauncherTest {
  private val context: Context = ApplicationProvider.getApplicationContext()

  @Test
  fun `writes the error log only when the fatal error header is enabled`() {
    val logger = UpdatesLogger(context.filesDir)
    val errorLogFile = File(context.filesDir, "expo-error.log")
    // The launcher writes the error log before `launch` returns on this dispatcher.
    val launcherScope = CoroutineScope(Dispatchers.Unconfined)

    NoDatabaseLauncher(context, logger, Exception("launch failed"), launcherScope, enableFatalErrorHeader = false)
    Assert.assertFalse(errorLogFile.exists())

    NoDatabaseLauncher(context, logger, Exception("launch failed"), launcherScope)
    Assert.assertEquals("java.lang.Exception: launch failed", errorLogFile.readText())
  }
}
