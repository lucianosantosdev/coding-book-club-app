package dev.lucianosantos.bookclub

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
