package dto

import kotlinx.serialization.Serializable

@Serializable
data class OrderDto(
    val id: Long? = null,
    val petId: Long? = null,
    val quantity: Int? = null,
    val shipDate: String? = null,
    val status: String? = null,
    val complete: Boolean? = null
)
