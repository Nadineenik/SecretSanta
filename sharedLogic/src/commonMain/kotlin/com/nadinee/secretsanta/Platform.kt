package com.nadinee.secretsanta

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
