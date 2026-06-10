package com.github.georgeh1998.timer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform