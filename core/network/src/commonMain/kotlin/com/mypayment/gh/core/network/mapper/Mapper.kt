package com.mypayment.gh.core.network.mapper

fun interface Mapper<I, O> {
    fun map(input: I): O
}
