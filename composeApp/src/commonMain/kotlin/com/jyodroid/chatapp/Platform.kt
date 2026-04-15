package com.jyodroid.chatapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform