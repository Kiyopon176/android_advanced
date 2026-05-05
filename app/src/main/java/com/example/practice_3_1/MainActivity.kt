package com.example.practice_3_1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.practice_3_1.di.ViewModelFactory
import com.example.practice_3_1.ui.PostViewModel
import com.example.practice_3_1.ui.ocr.TextRecognizerActivity
import com.example.practice_3_1.ui.theme.Practice_3_1Theme
import javax.inject.Inject

/**
 * Entry point of the app.
 *
 * Dagger injects [ViewModelFactory] via field injection (@Inject lateinit var).
 * The ViewModel is then obtained through the injected factory — no direct
 * instantiation of any dependency class occurs here.
 *
 * Deep-link support: myapp://posts  or  myapp://posts/{id}
 * When opened via deep link the posts list is shown; if an id is provided
 * in the path the matching post card is visually highlighted.
 */
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var viewModelFactory: ViewModelFactory

    private val viewModel: PostViewModel by viewModels { viewModelFactory }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Inject BEFORE super.onCreate so that viewModelFactory is ready
        (application as App).appComponent.inject(this)
        super.onCreate(savedInstanceState)

        viewModel.loadPosts()

        // Parse optional deep-link post id: myapp://posts/42  → deepLinkPostId = 42
        val deepLinkPostId: Int? = intent?.data
            ?.takeIf { it.scheme == "myapp" && it.host == "posts" }
            ?.lastPathSegment
            ?.toIntOrNull()

        setContent {
            Practice_3_1Theme {
                val posts by viewModel.posts.observeAsState(emptyList())
                val context = LocalContext.current

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(title = { Text("Posts") })
                    },
                    floatingActionButton = {
                        FloatingActionButton(onClick = {
                            context.startActivity(
                                android.content.Intent(context, TextRecognizerActivity::class.java)
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Распознать текст с камеры"
                            )
                        }
                    }
                ) { paddingValues ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        LazyColumn(
                            modifier = Modifier.testTag("posts_list"),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            items(posts) { post ->
                                // Highlight the card that matches the deep-link id
                                val isHighlighted = deepLinkPostId != null && post.id == deepLinkPostId
                                Card(
                                    modifier = Modifier
                                        .testTag("post_item")
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    colors = if (isHighlighted) {
                                        CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    } else {
                                        CardDefaults.cardColors()
                                    }
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = post.title,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = post.body,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
