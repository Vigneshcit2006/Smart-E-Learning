package com.l2m.elearning.ui.activities

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.l2m.elearning.R
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented UI smoke test: verifies the splash screen inflates and shows its app-name label.
 * Requires a connected device/emulator (this app's Firebase calls will no-op/log-fail without a
 * real google-services.json, which is expected for this scaffold — see README).
 */
@RunWith(AndroidJUnit4::class)
class SplashActivityTest {

    @Test
    fun splashScreen_displaysAppName() {
        ActivityScenario.launch(SplashActivity::class.java).use {
            onView(withId(R.id.text_app_name)).check(matches(isDisplayed()))
        }
    }
}
