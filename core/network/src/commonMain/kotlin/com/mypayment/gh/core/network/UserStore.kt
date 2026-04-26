package com.mypayment.gh.core.network

interface UserStore {
    fun save(phone: String?, firstName: String?, lastName: String?)
    fun getPhone(): String?
    fun getFirstName(): String?
    fun getLastName(): String?
    fun clear()
}

class InMemoryUserStore : UserStore {
    private var phone: String? = null
    private var firstName: String? = null
    private var lastName: String? = null

    override fun save(phone: String?, firstName: String?, lastName: String?) {
        this.phone = phone
        this.firstName = firstName
        this.lastName = lastName
    }

    override fun getPhone() = phone
    override fun getFirstName() = firstName
    override fun getLastName() = lastName
    override fun clear() { phone = null; firstName = null; lastName = null }
}
