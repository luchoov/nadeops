package com.nadeops.app.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect(
        packageName = "com.nadeops.app",
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()

        device.wait(Until.hasObject(By.text("Mirage")), 5_000)
        device.findObject(By.text("Mirage"))?.click()

        device.wait(Until.hasObject(By.text("Smokes")), 5_000)
        device.findObject(By.text("Smokes"))?.click()

        device.wait(Until.hasObject(By.text("Window Instant")), 5_000)
        device.findObject(By.text("Window Instant"))?.click()

        device.wait(Until.hasObject(By.text("Lineup")), 5_000)
    }
}
