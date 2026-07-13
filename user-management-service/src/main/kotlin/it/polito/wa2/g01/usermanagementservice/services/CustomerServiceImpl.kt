package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.controllers.CustomerEmailConflictException
import it.polito.wa2.g01.usermanagementservice.controllers.CustomerNotFoundException
import it.polito.wa2.g01.usermanagementservice.controllers.NotACustomerException
import it.polito.wa2.g01.usermanagementservice.controllers.UserNotFoundException
import it.polito.wa2.g01.usermanagementservice.dtos.CustomerDTO
import it.polito.wa2.g01.usermanagementservice.dtos.toCustomerDTO
import it.polito.wa2.g01.usermanagementservice.dtos.toCustomerEntity
import it.polito.wa2.g01.usermanagementservice.entities.Customer
import it.polito.wa2.g01.usermanagementservice.entities.UserReliabilityScore
import it.polito.wa2.g01.usermanagementservice.repositories.CustomerRepository
import it.polito.wa2.g01.usermanagementservice.repositories.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class CustomerServiceImpl(
    private val customerRepository: CustomerRepository,
    private val userRepository: UserRepository
) : CustomerService {

    private val logger = LoggerFactory.getLogger(CustomerServiceImpl::class.java)

    override fun createCustomer(dto: CustomerDTO): CustomerDTO {
        logger.info("[createCustomer] Attempting to create customer with email='{}'", dto.email)

        // Check if a customer already exists with the same e-mail address
        val existing = customerRepository.findByEmail(dto.email ?: "")
        if (existing != null) {
            logger.warn("[createCustomer] Email '{}' already in use", dto.email)
            throw CustomerEmailConflictException(dto.email ?: "")
        }

        val customer = dto.toCustomerEntity()
        val saved = customerRepository.save(customer)
        logger.info("[createCustomer] Successfully created customer with ID={}", saved.getId())
        return saved.toCustomerDTO()
    }

    override fun updateCustomer(id: Long, dto: CustomerDTO): CustomerDTO {
        logger.info("[updateCustomer] Attempting to update customer with ID={}", id)
        val customer = userRepository.findById(id).orElseThrow{
            logger.warn("[updateCustomer] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        // Checking whether the user found is actually a customer
        if (customer !is Customer) {
            logger.warn("[updateCustomer] User with ID={} is not a Customer", id)
            throw NotACustomerException(id)
        }

        // Check if the email has changed and if someone else already has that email
        val newEmail = dto.email
        if (newEmail != null && newEmail != customer.email) {
            val emailOwner = customerRepository.findByEmail(newEmail)
            if (emailOwner != null && emailOwner.getId() != customer.getId()) {
                logger.warn("[updateCustomer] Email '{}' already used by another customer", newEmail)
                throw CustomerEmailConflictException(newEmail)
            }
            customer.email = newEmail
        }

        customer.phone = dto.phone ?: customer.phone
        customer.birthDate = dto.birthDate
        customer.preferences = dto.preferences ?: customer.preferences
        customer.eligibility = dto.eligibility ?: customer.eligibility

        // Addition of the new reliability score
        val newScore = UserReliabilityScore(
            user = customer,
            score = dto.avgReliabilityScore   // here we use the value we receive
        )
        customer.reliabilityScores.add(newScore)
        customerRepository.save(customer)

        customer.firstName = dto.firstName ?: customer.firstName
        customer.lastName = dto.lastName ?: customer.lastName

        val updated = customerRepository.save(customer)

        logger.info("[updateCustomer] Successfully updated customer with ID={}", id)

        return updated.toCustomerDTO()
    }

    override fun deleteCustomer(id: Long) {
        logger.info("[deleteCustomer] Attempting to delete customer with ID={}", id)

        val customer = userRepository.findById(id).orElseThrow{
            logger.warn("[deleteCustomer] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        // Checking whether the user found is actually a customer
        if (customer !is Customer) {
            logger.warn("[deleteCustomer] User with ID={} is not a Customer", id)
            throw NotACustomerException(id)
        }
        customerRepository.deleteById(id)
        logger.info("[deleteCustomer] Successfully deleted customer with ID={}", id)
    }

    override fun isCustomerEligible(id: Long): Boolean {
        logger.info("[isCustomerEligible] Checking eligibility for customer ID={}", id)
        val customer = userRepository.findById(id).orElseThrow{
            logger.warn("[isCustomerEligible] User with ID={} not found", id)
            UserNotFoundException(id)
        }

        if (customer !is Customer) {
            logger.warn("[isCustomerEligible] User with ID={} is not a Customer", id)
            throw NotACustomerException(id)
        }

        val eligible = customer.eligibility ?: false
        logger.info("[isCustomerEligible] Customer ID={} eligibility={}", id, eligible)
        return eligible
    }


    override fun getCustomerByEmail(email: String): CustomerDTO {
        logger.info("[getCustomerByEmail] Fetching customer with email='{}'", email)
        val customer = customerRepository.findByEmail(email) ?: throw CustomerNotFoundException(email)
        return customer.toCustomerDTO()
    }

    override fun rateCustomer(customerId: Long, rating: Double): CustomerDTO {
        val customer = customerRepository.findById(customerId).orElseThrow {
            CustomerNotFoundException(customerId.toString())
        }

        if (rating !in 1.0..5.0) {
            throw IllegalArgumentException("Rating must be between 1 and 5")
        }

        logger.info("Adding new rating $rating for customer ID=${customer.getId()} ")
        val newScore = UserReliabilityScore(
            user = customer,
            score = rating
        )

        customer.reliabilityScores.add(newScore)

        val updatedCustomer = customerRepository.save(customer)

        logger.info("New rating $rating added for customer ID=${updatedCustomer.getId()} (avg=${updatedCustomer.avgReliabilityScore})")

        return updatedCustomer.toCustomerDTO()

    }


}
