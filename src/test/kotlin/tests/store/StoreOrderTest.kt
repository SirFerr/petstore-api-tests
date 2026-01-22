package tests.store

import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import tests.BaseApiTest
import util.TestData
import util.eventually

@Tag("store")
class StoreOrderTest : BaseApiTest() {

    @Test
    @DisplayName("GET /store/inventory returns counts map")
    fun inventoryReturnsMap(): Unit = runBlocking {
        val (status, inv) = client.storeInventory()
        Assertions.assertThat(status.value).isEqualTo(200)
        Assertions.assertThat(inv).isNotNull
        Assertions.assertThat(inv!!).isNotEmpty
        Assertions.assertThat(inv.values).allMatch { it >= 0 }
    }

    @Test
    @DisplayName("POST /store/order then GET /store/order/{id}")
    fun placeOrderThenGet(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (_, createdPet) = client.createPet(pet)
        val petId = createdPet!!.id!!
        tracker.trackPet(petId)

        val order = TestData.newOrder(petId)
        val (postStatus, createdOrder) = client.placeOrder(order)
        Assertions.assertThat(postStatus.value).isIn(200, 201)
        Assertions.assertThat(createdOrder).isNotNull

        val orderId = createdOrder!!.id!!
        tracker.trackOrder(orderId)

        eventually {
            val (getStatus, loaded) = client.getOrder(orderId)
            Assertions.assertThat(getStatus.value).isEqualTo(200)
            Assertions.assertThat(loaded!!.id).isEqualTo(orderId)
            Assertions.assertThat(loaded.petId).isEqualTo(petId)
        }
    }

    @Test
    @DisplayName("DELETE /store/order/{id} removes order")
    fun deleteOrderRemovesIt(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (_, createdPet) = client.createPet(pet)
        val petId = createdPet!!.id!!
        tracker.trackPet(petId)

        val (_, createdOrder) = client.placeOrder(TestData.newOrder(petId))
        val orderId = createdOrder!!.id!!
        tracker.trackOrder(orderId)

        val delStatus = client.deleteOrder(orderId)
        Assertions.assertThat(delStatus.value).isIn(200, 204)

        val (getStatus, _) = client.getOrder(orderId)
        Assertions.assertThat(getStatus.value).isIn(404, 400)
    }
}