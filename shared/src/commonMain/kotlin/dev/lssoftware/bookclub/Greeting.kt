package dev.lssoftware.bookclub

class Greeting(
    private val platform: Platform,
) {
    fun greet(): String = sayHello(platform.name)
}
