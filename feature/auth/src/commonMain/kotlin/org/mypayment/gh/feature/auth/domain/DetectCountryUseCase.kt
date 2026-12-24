package org.mypayment.gh.feature.auth.domain

/** The ISO 3166 code of the country the device appears to be in, or null if unknown. */
fun interface DetectCountryUseCase {
    suspend operator fun invoke(): String?
}
