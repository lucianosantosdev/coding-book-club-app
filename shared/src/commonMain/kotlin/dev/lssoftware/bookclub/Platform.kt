package dev.lssoftware.bookclub

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
