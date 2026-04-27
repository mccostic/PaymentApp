package org.mypayment.gh.feature.account.data.model

import com.mypayment.gh.core.network.model.PaginationDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccountDto(
    val id: Long,
    @SerialName("provider_id") val providerId: Int? = null,
    @SerialName("provider_name") val providerName: String? = null,
    @SerialName("provider_code") val providerCode: String? = null,
    val type: String? = null,
    @SerialName("account_number_last4") val accountNumberLast4: String? = null,
    @SerialName("account_label") val accountLabel: String? = null,
    @SerialName("account_holder_name") val accountHolderName: String? = null,
    @SerialName("provider_currency") val providerCurrency: String? = null,
    @SerialName("is_default") val isDefault: Int = 0,
    @SerialName("is_active") val isActive: Int = 1
)

@Serializable
data class AccountsResponse(
    val ok: Boolean? = null,
    val accounts: List<AccountDto>? = null,
    val pagination: PaginationDto? = null
)

@Serializable
data class AccountResponse(
    val ok: Boolean? = null,
    val account: AccountDto? = null
)

@Serializable
data class AddAccountResponse(
    val ok: Boolean? = null,
    val id: Int? = null,
    val message: String? = null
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

@Serializable
data class AccountResponse(
    val ok: Boolean? = null,
    val account: AccountDto? = null
)

@Serializable
data class AddAccountResponse(
    val ok: Boolean? = null,
    val id: Int? = null,
    val message: String? = null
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
