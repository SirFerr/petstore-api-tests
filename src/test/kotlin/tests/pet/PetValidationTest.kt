package tests.pet

import dto.PetDto
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import tests.BaseApiTest

@Tag("pet")
class PetValidationTest : BaseApiTest() {

    @Test
    @DisplayName("GET /pet/{id}: with zero id returns 400/404")
    fun getPetWithZeroId(): Unit = runBlocking {
        val (status, _) = client.getPet(0)

        assertThat(status.value).isIn(400, 404)
    }

    @Test
    @DisplayName("GET /pet/{id} with negative id returns 400/404")
    fun getInvalidIdReturnsError(): Unit = runBlocking {
        val (status, _) = client.getPet(-1)
        assertThat(status.value).isIn(400, 404)
    }
}
