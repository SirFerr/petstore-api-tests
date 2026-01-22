package tests.user

import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import tests.BaseApiTest
import util.TestData
import util.eventually

@Tag("user")
class UserCrudTest : BaseApiTest() {

    @Test
    @DisplayName("POST /user then GET /user/{username}")
    fun createThenGetUser(): Unit = runBlocking {
        val user = TestData.newUser()

        val postStatus = client.createUser(user)
        assertThat(postStatus.value).isIn(200, 201)
        tracker.trackUser(user.username)

        eventually {
            val (getStatus, loaded) = client.getUser(user.username)
            assertThat(getStatus.value).isEqualTo(200)
            assertThat(loaded!!.username).isEqualTo(user.username)
            assertThat(loaded.email).isEqualTo(user.email)
        }
    }

    @Test
    @DisplayName("PUT /user/{username} updates user")
    fun updateUser(): Unit = runBlocking {
        val user = TestData.newUser()
        client.createUser(user)
        tracker.trackUser(user.username)

        val updated = user.copy(firstName = "Updated", lastName = "Name")
        val putStatus = client.updateUser(user.username, updated)
        assertThat(putStatus.value).isIn(200, 204)

        eventually {
            val (getStatus, loaded) = client.getUser(user.username)
            assertThat(getStatus.value).isEqualTo(200)
            assertThat(loaded!!.firstName).isEqualTo("Updated")
            assertThat(loaded.lastName).isEqualTo("Name")
        }
    }

    @Test
    @DisplayName("DELETE /user/{username} removes user")
    fun deleteUser(): Unit = runBlocking {
        val user = TestData.newUser()
        client.createUser(user)
        tracker.trackUser(user.username)

        val delStatus = client.deleteUser(user.username)
        assertThat(delStatus.value).isIn(200, 204)

        val (getStatus, _) = client.getUser(user.username)
        assertThat(getStatus.value).isIn(404, 400)
    }
}
