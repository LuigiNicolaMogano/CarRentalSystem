package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO

interface CustomerService {
    fun createCustomer(dto: CustomerDTO): CustomerDTO
    fun updateCustomer(id: Long, dto: CustomerDTO): CustomerDTO
    fun deleteCustomer(id: Long)
    fun isCustomerEligible(id: Long): Boolean
    fun getCustomerByEmail(email: String): CustomerDTO
    fun rateCustomer(customerId: Long, rating: Double): CustomerDTO
}
