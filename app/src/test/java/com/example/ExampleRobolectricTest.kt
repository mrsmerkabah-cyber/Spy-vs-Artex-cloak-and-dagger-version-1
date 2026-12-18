package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.GameViewModel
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
    assertEquals("Spy vs Artex", appName)
  }

  @Test
  fun `maze movement collects chip and konami unlocks archive`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)
    val initial = vm.uiState.value
    assertEquals(1, initial.maze.playerX)
    assertEquals(1, initial.maze.playerY)
    assertEquals(2, initial.maze.chipsTotal)

    // Move right onto floor and chip at (6,1) in Level 1
    repeat(5) { vm.tryMoveMaze(1, 0) }
    assertEquals(6, vm.uiState.value.maze.playerX)
    assertEquals(1, vm.uiState.value.maze.chipsGot)

    // Konami sequence unlocks all 5 caches
    listOf("UP", "UP", "DOWN", "DOWN", "LEFT", "RIGHT", "LEFT", "RIGHT", "B", "A").forEach {
      vm.feedOverrideInput(it)
    }
    assertTrue(vm.uiState.value.archiveUnlocked)
    assertEquals(5, vm.uiState.value.unlockedCacheCount)
  }

  @Test
  fun `wargames scan and shield advance turn`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)
    vm.selectWarSector(4)
    vm.warDoScan()
    assertEquals(2, vm.uiState.value.war.turn)
    assertEquals(1, vm.uiState.value.war.scans[4])
    vm.warShield()
    assertEquals(3, vm.uiState.value.war.turn)
  }

  @Test
  fun `world geo data maps real cities to aligned sectors`() {
    val anchorage = com.example.model.WorldGeoData.REAL_CITIES.first { it.name == "Anchorage" }
    val washington = com.example.model.WorldGeoData.REAL_CITIES.first { it.name == "Washington" }
    val tokyo = com.example.model.WorldGeoData.REAL_CITIES.first { it.name == "Tokyo" }
    val sydney = com.example.model.WorldGeoData.REAL_CITIES.first { it.name == "Sydney" }

    assertEquals("A1", com.example.model.GameContent.sectorCode(anchorage.sectorIndex))
    assertEquals("B2", com.example.model.GameContent.sectorCode(washington.sectorIndex))
    assertEquals("F2", com.example.model.GameContent.sectorCode(tokyo.sectorIndex))
    assertEquals("F4", com.example.model.GameContent.sectorCode(sydney.sectorIndex))
  }
}
