package expo.modules.updates

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class UpdatesConfigurationTest {
  @Test
  fun `getNormalizedUrlOrigin should support known scheme with unknown port number`() {
    val mockedUri = mockk<Uri>()
    every { mockedUri.scheme } returns "https"
    every { mockedUri.host } returns "exp.host"
    every { mockedUri.port } returns -1
    Truth.assertThat(getNormalizedUrlOrigin(mockedUri)).isEqualTo("https://exp.host")
  }

  @Test
  fun `getNormalizedUrlOrigin should support known scheme with explicit default port number`() {
    val mockedUri = mockk<Uri>()
    every { mockedUri.scheme } returns "https"
    every { mockedUri.host } returns "exp.host"
    every { mockedUri.port } returns 443
    Truth.assertThat(getNormalizedUrlOrigin(mockedUri)).isEqualTo("https://exp.host")
  }

  @Test
  fun `getNormalizedUrlOrigin should support known scheme with explicit non-default port number`() {
    val mockedUri = mockk<Uri>()
    every { mockedUri.scheme } returns "https"
    every { mockedUri.host } returns "exp.host"
    every { mockedUri.port } returns 47
    Truth.assertThat(getNormalizedUrlOrigin(mockedUri)).isEqualTo("https://exp.host:47")
  }

  @Test
  fun `isValidRequestHeadersOverride should return true for headers matched with embedded headers`() {
    val originalEmbeddedRequestHeaders = mapOf(
      "expo-channel-name" to "default"
    )
    val requestHeadersOverride = mapOf(
      "Expo-Channel-Name" to "preview"
    )
    Truth.assertThat(
      UpdatesConfiguration.isValidRequestHeadersOverride(
        originalEmbeddedRequestHeaders = originalEmbeddedRequestHeaders,
        requestHeadersOverride = requestHeadersOverride
      )
    ).isTrue()
  }

  @Test
  fun `isValidRequestHeadersOverride should return false for headers unmatched with embedded headers`() {
    val originalEmbeddedRequestHeaders = mapOf(
      "expo-channel-name" to "default"
    )
    val requestHeadersOverride = mapOf(
      "Expo-Channel-Name" to "preview",
      "X-Custom" to "custom"
    )
    Truth.assertThat(
      UpdatesConfiguration.isValidRequestHeadersOverride(
        originalEmbeddedRequestHeaders = originalEmbeddedRequestHeaders,
        requestHeadersOverride = requestHeadersOverride
      )
    ).isFalse()
  }

  @Test
  fun `isValidRequestHeadersOverride should return false for Host override header`() {
    val originalEmbeddedRequestHeaders = mapOf(
      "expo-channel-name" to "default",
      "Host" to "example.org"
    )
    val requestHeadersOverride = mapOf(
      "Expo-Channel-Name" to "preview",
      "Host" to "override.org"
    )
    Truth.assertThat(
      UpdatesConfiguration.isValidRequestHeadersOverride(
        originalEmbeddedRequestHeaders = originalEmbeddedRequestHeaders,
        requestHeadersOverride = requestHeadersOverride
      )
    ).isFalse()
  }

  @Test
  fun `isValidRequestHeadersOverride should handle Host override header normalization`() {
    val originalEmbeddedRequestHeaders = mapOf(
      "expo-channel-name" to "default",
      " Host " to "example.org"
    )
    val requestHeadersOverride = mapOf(
      "Expo-Channel-Name" to "preview",
      " Host " to "override.org"
    )
    Truth.assertThat(
      UpdatesConfiguration.isValidRequestHeadersOverride(
        originalEmbeddedRequestHeaders = originalEmbeddedRequestHeaders,
        requestHeadersOverride = requestHeadersOverride
      )
    ).isFalse()
  }

  @Test
  fun `enableFatalErrorHeader is read from the manifest meta-data and defaults to true`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    Truth.assertThat(UpdatesConfiguration.getEnableFatalErrorHeader(context, null)).isTrue()

    shadowOf(context.packageManager).getInternalMutablePackageInfo(context.packageName).applicationInfo!!.metaData =
      Bundle().apply { putBoolean("expo.modules.updates.ENABLE_FATAL_ERROR_HEADER", false) }
    Truth.assertThat(UpdatesConfiguration.getEnableFatalErrorHeader(context, null)).isFalse()
  }

  @Test
  fun `updateUrl should fall back to embedded URL when override has only request headers`() {
    val embeddedUpdateUrl = Uri.parse("https://example.com/manifest")
    val config = UpdatesConfiguration(
      context = null,
      overrideMap = mapOf(
        UpdatesConfiguration.UPDATES_CONFIGURATION_UPDATE_URL_KEY to embeddedUpdateUrl,
        UpdatesConfiguration.UPDATES_CONFIGURATION_RUNTIME_VERSION_KEY to "1.0.0"
      ),
      disableAntiBrickingMeasures = true,
      configOverride = UpdatesConfigurationOverride(
        updateUrl = null,
        requestHeaders = mapOf("expo-channel-name" to "preview")
      )
    )
    Truth.assertThat(config.updateUrl).isEqualTo(embeddedUpdateUrl)
    Truth.assertThat(config.requestHeaders).containsExactly("expo-channel-name", "preview")
  }
}
