package dto

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: Long? = null,
    val name: String? = null
)
