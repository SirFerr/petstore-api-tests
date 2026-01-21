package dto

import kotlinx.serialization.Serializable

@Serializable
data class PetDto(
    val id: Long? = null,
    val category: CategoryDto? = null,
    val name: String,
    val photoUrls: List<String> = emptyList(),
    val tags: List<TagDto>? = null,
    val status: String? = null
)
