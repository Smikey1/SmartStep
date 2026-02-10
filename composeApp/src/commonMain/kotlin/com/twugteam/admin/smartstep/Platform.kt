package com.twugteam.admin.smartstep

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform