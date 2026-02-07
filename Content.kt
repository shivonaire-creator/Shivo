package com.example.eventapp

data class Content(
    val id: Int,
    val user_id: Int,
    val title: String,
    val description: String,
    val stream_url: String,
    val created_at: String
)
