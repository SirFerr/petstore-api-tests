package util

import client.HttpConfig
import dto.*
import java.time.Instant
import java.util.Random

object TestData {
    private val rnd = Random(HttpConfig.seed)

    fun newPet(
        status: String? = listOf("available", "pending", "sold").random(rnd),
        withTags: Boolean = true
    ): PetDto {
        val id = nextId()
        return PetDto(
            id = id,
            category = CategoryDto(id = nextId(), name = "cat-${nextId()}"),
            name = "pet-$id",
            photoUrls = listOf("https://example.com/$id.png"),
            tags = if (!withTags) null else listOf(TagDto(id = nextId(), name = "tag-${nextId()}")),
            status = status
        )
    }

    fun newOrder(petId: Long): OrderDto {
        val id = nextId()
        return OrderDto(
            id = id,
            petId = petId,
            quantity = rnd.nextInt(1, 5),
            shipDate = Instant.now().toString(),
            status = listOf("placed", "approved", "delivered").random(rnd),
            complete = rnd.nextBoolean()
        )
    }

    fun newUser(): UserDto {
        val id = nextId()
        val username = "user_$id"
        return UserDto(
            id = id,
            username = username,
            firstName = "FN$id",
            lastName = "LN$id",
            email = "u$id@example.com",
            password = "p$id",
            phone = "+100000$id",
            userStatus = rnd.nextInt(0, 2)
        )
    }

    private fun nextId(): Long =
        System.currentTimeMillis() + rnd.nextInt(0, 1_000_000)
}

private fun <T> List<T>.random(rnd: Random): T = this[rnd.nextInt(this.size)]
