package com.example.reviewsapp.data.repository

import android.util.Log
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.data.remote.RetrofitInstance

class ReviewRepository {

    private val api = RetrofitInstance.api

    suspend fun getReviews(): List<Review> {
        return try {
            val response = api.getReviews()
            Log.d("ReviewRepo", "GET all code=${response.code()}")
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("ReviewRepo", "GET all failed", e)
            emptyList()
        }
    }

    suspend fun getReviewById(id: Int): Review? {
        return try {
            val response = api.getReviewById(id)
            Log.d("ReviewRepo", "GET by id code=${response.code()}")
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            Log.e("ReviewRepo", "GET by id failed", e)
            null
        }
    }

    suspend fun addReview(review: Review): Review? {
        return try {
            val response = api.addReview(review)
            Log.d(
                "ReviewRepo",
                "POST code=${response.code()} error=${response.errorBody()?.string()}"
            )
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            Log.e("ReviewRepo", "POST failed", e)
            null
        }
    }

    suspend fun updateReview(id: Int, review: Review): Review? {
        return try {
            val response = api.updateReview(id, review)
            Log.d(
                "ReviewRepo",
                "PUT code=${response.code()} error=${response.errorBody()?.string()}"
            )
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            Log.e("ReviewRepo", "PUT failed", e)
            null
        }
    }

    suspend fun deleteReview(id: Int): Boolean {
        return try {
            val response = api.deleteReview(id)
            Log.d("ReviewRepo", "DELETE code=${response.code()}")
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("ReviewRepo", "DELETE failed", e)
            false
        }
    }
}