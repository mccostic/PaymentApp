package org.mypayment.gh.feature.account.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccountDto(
    val id: Long,
    @SerialName("account_number") val accountNumber: String,
    @SerialName("account_label") val accountLabel: String? = null,
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = true,
    val provider: AccountProviderDto? = null
)

@Serializable
data class AccountProviderDto(
    val id: Int,
    val name: String,
    val type: String
)

@Serializable
data class AccountsResponse(
    val ok: Boolean? = null,
    val data: List<AccountDto>? = null
)

@Serializable
data class AccountResponse(
    val ok: Boolean? = null,
    val data: AccountDto? = null
)

@Serializable
data class CreateAccountRequest(
    @SerialName("provider_id") val providerId: Int,
    @SerialName("account_number") val accountNumber: String,
    @SerialName("account_label") val accountLabel: String? = null,
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class UpdateAccountRequest(
    @SerialName("is_default") val isDefault: Boolean? = null,
    @SerialName("is_active") val isActive: Boolean? = null,
    @SerialName("account_label") val accountLabel: String? = null
)
