package com.mypayment.gh.core.network

fun interface Mapper<I, O> {
    fun map(input: I): O
}