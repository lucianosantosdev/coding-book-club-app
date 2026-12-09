package dev.lssoftware.bookclub

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingTest {

    @Test
    fun `greets the given platform by name`() {
        // given
        val greeting = Greeting(platform = FakePlatform(name = "TestOS 1.0"))

        // when
        val message = greeting.greet()

        // then
        assertEquals("Hello, TestOS 1.0!", message)
    }

    @Test
    fun `sayHello wraps the name in a hello message`() {
        assertEquals("Hello, Ada!", sayHello("Ada"))
    }
}
