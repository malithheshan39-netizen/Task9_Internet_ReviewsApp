package com.example.reviewsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.reviewsapp.ui.screen.reviewform.ReviewFormScreen
import com.example.reviewsapp.ui.screen.reviewlist.ReviewListScreen

object ReviewDestinations {
    const val REVIEW_LIST = "review_list"
    const val REVIEW_FORM = "review_form"
    const val REVIEW_ID_ARG = "reviewId"
}

@Composable
fun ReviewNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ReviewDestinations.REVIEW_LIST
    ) {
        composable(ReviewDestinations.REVIEW_LIST) {
            ReviewListScreen(
                onAddReviewClick = {
                    navController.navigate(ReviewDestinations.REVIEW_FORM)
                },
                onEditReviewClick = { reviewId ->
                    navController.navigate(
                        "${ReviewDestinations.REVIEW_FORM}?${ReviewDestinations.REVIEW_ID_ARG}=$reviewId"
                    )
                }
            )
        }

        composable(
            route = "${ReviewDestinations.REVIEW_FORM}?${ReviewDestinations.REVIEW_ID_ARG}={${ReviewDestinations.REVIEW_ID_ARG}}",
            arguments = listOf(
                navArgument(ReviewDestinations.REVIEW_ID_ARG) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val reviewId = backStackEntry.arguments
                ?.getInt(ReviewDestinations.REVIEW_ID_ARG) ?: -1

            ReviewFormScreen(
                reviewId = reviewId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}