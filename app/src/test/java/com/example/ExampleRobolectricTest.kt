package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    assertEquals("Mini App Store", appName)
  }

  @Test
  fun `verify app catalog contains all five sample apps`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = AppManager.getInstance(context)
    val apps = manager.allApps

    assertEquals(5, apps.size)
    assertNotNull(manager.getAppById("app_calculator"))
    assertNotNull(manager.getAppById("app_notes"))
    assertNotNull(manager.getAppById("app_tictactoe"))
    assertNotNull(manager.getAppById("app_flashlight"))
    assertNotNull(manager.getAppById("app_2048"))
  }

  @Test
  fun `verify search and filter logic`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = AppManager.getInstance(context)

    val gameApps = manager.searchAndFilter("", "Games")
    assertEquals(2, gameApps.size)

    val calcSearch = manager.searchAndFilter("calculator", "All")
    assertEquals(1, calcSearch.size)
    assertEquals("Calculator Pro", calcSearch[0].name)
  }

  @Test
  fun `verify install and uninstall lifecycle`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = AppManager.getInstance(context)

    manager.installApp("app_calculator")
    assertTrue(manager.isInstalled("app_calculator"))

    manager.uninstallApp("app_calculator")
    assertTrue(!manager.isInstalled("app_calculator"))
  }
}
