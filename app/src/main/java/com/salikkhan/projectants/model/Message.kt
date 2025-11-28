package com.salikkhan.projectants.model

/**
 * Represents a message in the chat.
 */
data class Message(
    val sender: String,
    val content: String,
    val timestamp: Long
)