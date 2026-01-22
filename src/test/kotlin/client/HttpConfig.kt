package client

object HttpConfig {
    val baseUrl: String =
        System.getProperty("petstore.baseUrl+", "https://petstore.swagger.io/v2")

    val connectTimeoutMs: Long =
        System.getProperty("petstore.connectTimeoutMs", "5000").toLong()

    val requestTimeoutMs: Long =
        System.getProperty("petstore.requestTimeoutMs", "15000").toLong()

    val socketTimeoutMs: Long =
        System.getProperty("petstore.socketTimeoutMs", "15000").toLong()

    val seed: Long =
        System.getProperty("petstore.seed", "318").toLong()
}
