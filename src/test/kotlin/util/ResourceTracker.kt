package util

import client.PetstoreClient
import kotlinx.coroutines.coroutineScope

class ResourceTracker(
    private val client: PetstoreClient
) {
    private val pets = mutableListOf<Long>()
    private val orders = mutableListOf<Long>()
    private val users = mutableListOf<String>()

    fun trackPet(id: Long) = apply { pets += id }

    fun trackOrder(id: Long) = apply { orders += id }

    fun trackUser(username: String) = apply { users += username }

    suspend fun cleanup() = coroutineScope {
        orders.asReversed().forEach { runCatching { client.deleteOrder(it) } }
        pets.asReversed().forEach { runCatching { client.deletePet(it) } }
        users.asReversed().forEach { runCatching { client.deleteUser(it) } }

        orders.clear()
        pets.clear()
        users.clear()
    }
}
