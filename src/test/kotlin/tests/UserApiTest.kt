package tests

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import util.TestData
import util.eventually

@Tag("user")
class UserApiTest : BaseApiTest() {

    @Test
    @DisplayName("POST /user then GET /user/{username}")
    fun createThenGetUser(): Unit = kotlinx.coroutines.runBlocking {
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
    fun updateUser(): Unit = kotlinx.coroutines.runBlocking {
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
        }
    }

    @Test
    @DisplayName("DELETE /user/{username} removes user")
    fun deleteUser(): Unit = kotlinx.coroutines.runBlocking {
        val user = TestData.newUser()
        client.createUser(user)
        tracker.trackUser(user.username)

        val delStatus = client.deleteUser(user.username)
        assertThat(delStatus.value).isIn(200, 204)

        val (getStatus, _) = client.getUser(user.username)
        assertThat(getStatus.value).isIn(404, 400)
    }

    @Test
    @DisplayName("GET /user/login and /user/logout (query params)")
    fun loginLogout(): Unit = kotlinx.coroutines.runBlocking {
        val user = TestData.newUser()
        client.createUser(user)
        tracker.trackUser(user.username)

        val (loginStatus, loginBody) = client.login(user.username, user.password!!)
        assertThat(loginStatus.value).isEqualTo(200)
        assertThat(loginBody).contains("logged in")

        val logoutStatus = client.logout()
        assertThat(logoutStatus.value).isEqualTo(200)
    }
}
