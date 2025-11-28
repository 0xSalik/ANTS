package com.salikkhan.projectants.logic

import java.util.Locale
import kotlin.random.Random

object AntsProtocol {

    /**
     * Simulates a Small Language Model to compress text into a hex "vector".
     *
     * @param text The input string.
     * @return A hex string representing the compressed vector.
     */
    fun compressToVector(text: String): String {
        val lowercasedText = text.lowercase(Locale.ROOT)
        return when {
            lowercasedText.contains("help") -> "0xA1"
            lowercasedText.contains("food") -> "0xB2"
            else -> {
                // Generate a random 16-byte hex string
                val randomBytes = Random.nextBytes(16)
                "0x" + randomBytes.joinToString("") { "%02x".format(it) }
            }
        }
    }

    /**
     * Decides whether a packet should be forwarded based on pheromone levels.
     *
     * @param packetPheromone The pheromone level of the incoming packet.
     * @param myPheromone The pheromone level of the current device.
     * @return True if the packet should be forwarded, false otherwise.
     */
    fun shouldForwardPacket(packetPheromone: Int, myPheromone: Int): Boolean {
        return packetPheromone > myPheromone
    }
}
