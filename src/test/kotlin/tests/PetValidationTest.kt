package tests

import dto.PetDto
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("pet")
class PetValidationTest : BaseApiTest() {

    @Test
    @DisplayName("POST /pet without required name returns 400/405/500 depending on impl")
    fun createPetWithoutName(): Unit = kotlinx.coroutines.runBlocking {
        val invalid = PetDto(id = System.currentTimeMillis(), name = "")
        val (status, _) = client.createPet(invalid)
        assertThat(status.value).isIn(400, 405, 500)
    }

    @Test
    @DisplayName("GET /pet/{id} with invalid id returns 400/404")
    fun getInvalidIdReturnsError(): Unit = kotlinx.coroutines.runBlocking {
        val (status, _) = client.getPet(-1)
        assertThat(status.value).isIn(400, 404)
    }
}
