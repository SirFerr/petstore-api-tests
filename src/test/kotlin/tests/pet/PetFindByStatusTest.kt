package tests.pet

import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import tests.BaseApiTest

@Tag("pet")
class PetFindByStatusTest : BaseApiTest() {

    companion object {
        @JvmStatic
        fun statusesProvider() = listOf(
            listOf("available"),
            listOf("pending"),
            listOf("sold"),
            listOf("available", "pending"),
            listOf("available", "available"),
            listOf("sold", "pending", "sold")
        )
    }

    @ParameterizedTest
    @MethodSource("statusesProvider")
    @DisplayName("GET /pet/findByStatus returns list for valid request")
    fun findByStatus(statuses: List<String>): Unit = runBlocking {
        val (status, pets) = client.findByStatus(statuses)
        assertThat(status.value).isEqualTo(200)
        assertThat(pets).isNotNull
    }


}
