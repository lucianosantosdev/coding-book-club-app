package dev.lssoftware.bookclub

class Greeting(
    private val platform: Platform = getPlatform(),
) {
    fun greet(): String = sayHello(platform.name)
}
