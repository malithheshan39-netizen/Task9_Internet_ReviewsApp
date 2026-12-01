package com.example.reviewsapp.ui.screen.reviewform

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.data.repository.ReviewRepository
import com.example.reviewsapp.ui.viewmodel.ReviewViewModel
import com.example.reviewsapp.ui.viewmodel.ReviewViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewFormScreen(
    reviewId: Int = -1,
    onBackClick: () -> Unit,
    viewModel: ReviewViewModel = viewModel(
        viewModelStoreOwner = androidx.activity.compose.LocalActivityResultRegistryOwner.current
                as ComponentActivity,
        factory = ReviewViewModelFactory(ReviewRepository())
    )
) {
    val reviews by viewModel.reviews.collectAsState()

    var author by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }

    // Fill the fields once when editing an existing review
    LaunchedEffect(reviewId, reviews) {
        if (reviewId != -1 && !loaded) {
            val existing = reviews.find { it.id == reviewId }
            if (existing != null) {
                author = existing.author
                comment = existing.comment
                score = existing.score.toString()
                loaded = true
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete review?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                Button(onClick = {
                    if (reviewId != -1) {
                        viewModel.deleteReview(reviewId)
                    }
                    showDeleteDialog = false
                    onBackClick()
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (reviewId == -1) "Add review" else "Edit review") },
                navigationIcon = {
                    Button(onClick = onBackClick) {
                        Text("Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Author") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Comment") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = score,
                onValueChange = { score = it },
                label = { Text("Score (1-5)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
                        .format(Date())

                    val newReview = Review(
                        id = if (reviewId == -1) 0 else reviewId,
                        author = author.ifBlank { "Anonymous" },
                        comment = comment.ifBlank { "No comment" },
                        score = (score.toIntOrNull() ?: 1).coerceIn(1, 5),
                        date = now
                    )

                    if (reviewId == -1) {
                        viewModel.addReview(newReview)
                    } else {
                        viewModel.updateReview(newReview)
                    }
                    onBackClick()
                }) {
                    Text(if (reviewId == -1) "Save review" else "Update review")
                }

                if (reviewId != -1) {
                    Button(onClick = { showDeleteDialog = true }) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}