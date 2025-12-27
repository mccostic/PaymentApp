package org.mypayment.gh.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform