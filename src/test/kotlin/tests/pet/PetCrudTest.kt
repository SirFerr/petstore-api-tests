package tests.pet

import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import tests.BaseApiTest
import util.TestData
import util.eventually

@Tag("pet")
@Tag("smoke")
class PetCrudTest : BaseApiTest() {

    @Test
    @DisplayName("POST /pet creates pet (basic)")
    fun postCreatesPetBasic(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (status, body) = client.createPet(pet)

        assertThat(status.value).isIn(200, 201)
        assertThat(body).isNotNull
        tracker.trackPet(body!!.id!!)

        assertThat(body.id).isEqualTo(pet.id)
        assertThat(body.name).isEqualTo(pet.name)
    }

    @Test
    @DisplayName("GET /pet/{id} returns created pet")
    fun getReturnsCreatedPet(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (_, created) = client.createPet(pet)
        tracker.trackPet(created!!.id!!)

        eventually {
            val (getStatus, loaded) = client.getPet(created.id)
            assertThat(getStatus.value).isEqualTo(200)
            assertThat(loaded!!.name).isEqualTo(pet.name)
        }
    }

    @Test
    @DisplayName("PUT /pet updates pet fields")
    fun putUpdatesPet(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (_, created) = client.createPet(pet)
        tracker.trackPet(created!!.id!!)

        val updatedPayload = created.copy(name = "Updated-${created.id}", status = "pending")
        val (putStatus, updated) = client.updatePet(updatedPayload)

        assertThat(putStatus.value).isIn(200, 201)
        assertThat(updated).isNotNull
        assertThat(updated!!.name).isEqualTo(updatedPayload.name)

        eventually {
            val (_, loaded) = client.getPet(created.id)
            assertThat(loaded!!.status).isEqualTo("pending")
        }
    }

    @Test
    @DisplayName("POST /pet/{id} updates via form (name/status)")
    fun postFormUpdatesPet(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (_, created) = client.createPet(pet)
        tracker.trackPet(created!!.id!!)

        val s = client.updatePetWithForm(created.id, name = "FormName-${created.id}", status = "sold")
        assertThat(s.value).isIn(200, 204)

        eventually {
            val (_, loaded) = client.getPet(created.id)
            assertThat(loaded).isNotNull
            assertThat(loaded!!.name).contains("FormName-")
            assertThat(loaded.status).isEqualTo("sold")
        }
    }

    @Test
    @DisplayName("DELETE /pet/{id} deletes pet")
    fun deleteDeletesPet(): Unit = runBlocking {
        val pet = TestData.newPet()
        val (_, created) = client.createPet(pet)
        val id = created!!.id!!
        tracker.trackPet(id)

        val delStatus = client.deletePet(id)
        assertThat(delStatus.value).isIn(200, 204)
        val (getStatus, _) = client.getPet(id)
        assertThat(getStatus.value).isIn(404, 400)
    }
}
