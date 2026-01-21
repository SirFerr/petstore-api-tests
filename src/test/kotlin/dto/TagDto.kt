package dto

import kotlinx.serialization.Serializable

@Serializable
data class TagDto(
    val id: Long? = null,
    val name: String? = null
)
