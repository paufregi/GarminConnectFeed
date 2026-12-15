package paufregi.connectfeed.presentation.app.renpho

import androidx.activity.ComponentActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import paufregi.connectfeed.presentation.ui.models.Status

@ExperimentalMaterial3Api
@ExperimentalTestApi
@RunWith(AndroidJUnit4::class)
class RenphoScreenTest {

    @Test
    fun `Empty form disables sign in`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            RenphoLoginContent(state = RenphoState())
        }

        onNodeWithText("Username").assertIsDisplayed()
        onNodeWithText("Password").assertIsDisplayed()
        onNodeWithText("Sign in").assertIsNotEnabled()
    }

    @Test
    fun `Filled form masks password`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            RenphoLoginContent(state = RenphoState(username = "test-user", password = "test-pass"))
        }

        onNodeWithText("test-user").assertIsDisplayed()
        onNodeWithText("•••••••••").assertIsDisplayed()
        onNodeWithText("Sign in").assertIsEnabled()
    }

    @Test
    fun `Loading status`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            RenphoLoginContent(state = RenphoState(status = Status.Loading))
        }

        onNodeWithTag("loading").assertIsDisplayed()
    }

    @Test
    fun `Failure status`() = runAndroidComposeUiTest<ComponentActivity> {
        var action: RenphoAction? = null
        setContent {
            RenphoLoginContent(
                state = RenphoState(status = Status.Failure("Invalid credentials")),
                onAction = { action = it },
            )
        }

        onNodeWithText("Login failed!").assertIsDisplayed()
        onNodeWithText("Something went wrong: Invalid credentials").assertIsDisplayed()
    }

    @Test
    fun `Success status welcomes user`() = runAndroidComposeUiTest<ComponentActivity> {
        setContent {
            RenphoLoginContent(state = RenphoState(status = Status.Success()))
        }

        onNodeWithText("Welcome").assertIsDisplayed()
        onNodeWithText("OK").assertIsDisplayed()
    }
}
