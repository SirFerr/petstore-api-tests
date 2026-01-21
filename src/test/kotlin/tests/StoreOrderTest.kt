package tests

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import util.TestData
import util.eventually

@Tag("store")
class StoreOrderTest : BaseApiTest() {

    @Test
    @DisplayName("GET /store/inventory returns counts map")
    fun inventoryReturnsMap(): Unit = kotlinx.coroutines.runBlocking {
        val (status, inv) = client.storeInventory()
        assertThat(status.value).isEqualTo(200)
        assertThat(inv).isNotNull
        assertThat(inv!!).isNotEmpty
        assertThat(inv.values).allMatch { it >= 0 }
    }

    @Test
    @DisplayName("POST /store/order then GET /store/order/{id}")
    fun placeOrderThenGet(): Unit = kotlinx.coroutines.runBlocking {
        val pet = TestData.newPet()
        val (_, createdPet) = client.createPet(pet)
        val petId = createdPet!!.id!!
        tracker.trackPet(petId)

        val order = TestData.newOrder(petId)
        val (postStatus, createdOrder) = client.placeOrder(order)
        assertThat(postStatus.value).isIn(200, 201)
        assertThat(createdOrder).isNotNull

        val orderId = createdOrder!!.id!!
        tracker.trackOrder(orderId)

        eventually {
            val (getStatus, loaded) = client.getOrder(orderId)
            assertThat(getStatus.value).isEqualTo(200)
            assertThat(loaded!!.id).isEqualTo(orderId)
            assertThat(loaded.petId).isEqualTo(petId)
        }
    }

    @Test
    @DisplayName("DELETE /store/order/{id} removes order")
    fun deleteOrderRemovesIt(): Unit = kotlinx.coroutines.runBlocking {
        val pet = TestData.newPet()
        val (_, createdPet) = client.createPet(pet)
        val petId = createdPet!!.id!!
        tracker.trackPet(petId)

        val (_, createdOrder) = client.placeOrder(TestData.newOrder(petId))
        val orderId = createdOrder!!.id!!
        tracker.trackOrder(orderId)

        val delStatus = client.deleteOrder(orderId)
        assertThat(delStatus.value).isIn(200, 204)

        val (getStatus, _) = client.getOrder(orderId)
        assertThat(getStatus.value).isIn(404, 400)
    }
}
