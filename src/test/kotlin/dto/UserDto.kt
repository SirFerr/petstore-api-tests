package dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Long? = null,
    val username: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String? = null,
    val password: String? = null,
    val phone: String? = null,
    val userStatus: Int? = null
)
