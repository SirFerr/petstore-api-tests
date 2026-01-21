package tests

import client.PetstoreClient
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import util.ResourceTracker

abstract class BaseApiTest {

    protected lateinit var client: PetstoreClient
    protected lateinit var tracker: ResourceTracker

    @BeforeEach
    fun baseSetup() {
        client = PetstoreClient()
        tracker = ResourceTracker(client)
    }

    @AfterEach
    fun baseTearDown() = runBlocking {
        try {
            tracker.cleanup()
        } finally {
            client.close()
        }
    }
}
