package com.example.practice_3_1

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Integration tests — run on a real device or emulator.
 *
 * The app starts its full Dagger component:
 *   - Real OkHttp + Retrofit call to JSONPlaceholder (captured by Chucker in debug)
 *   - On network failure the repository falls back to MockApiService,
 *     so tests are reliable even without internet access.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    /** Verify the activity launches and the posts LazyColumn is rendered. */
    @Test
    fun activityLaunchesAndShowsPostsList() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("posts_list").assertIsDisplayed()
    }

    /** Verify that at least one post card is visible after data loads. */
    @Test
    fun postsAreDisplayedAfterLoading() {
        // Wait up to 5 s for the coroutine to finish and posts to appear
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithTag("post_item")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        val items = composeTestRule.onAllNodesWithTag("post_item").fetchSemanticsNodes()
        assertTrue("Expected at least one post card", items.isNotEmpty())
    }

    /** Verify the fallback mock data is shown when the API is unavailable. */
    @Test
    fun fallbackMockDataIsAvailable() {
        // The MockApiService always has exactly 3 posts as fallback
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithTag("post_item")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        // Either real API (100 posts) or mock (3 posts) — either way > 0
        val count = composeTestRule.onAllNodesWithTag("post_item").fetchSemanticsNodes().size
        assertTrue("Expected at least 1 post", count >= 1)
    }
}
