package tests.user

import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import tests.BaseApiTest
import util.TestData

@Tag("user")
class UserAuthTest : BaseApiTest() {

    @Test
    @DisplayName("GET /user/login and /user/logout (query params)")
    fun loginLogout(): Unit = runBlocking {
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
