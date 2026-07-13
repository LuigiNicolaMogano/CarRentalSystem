package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.*
import it.polito.wa2.g01.reservationservice.entities.ReservationStatus
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import java.time.LocalDateTime

@Service
@Validated
interface ReservationService {

    /**
     Permissive: STAFF, FLEET MANAGER
     */
    fun getAllReservations(
        vehicleId: Long?,
        customerId: Long?,
        status: ReservationStatus?,
        startDate: LocalDateTime?,
        endDate: LocalDateTime?,
        pageable: Pageable
    ): Page<ReservationDTO>



    /**
    Permissive: STAFF, FLEET MANAGER,
    CUSTOMER can only see their own reservations
     */
    fun getReservationById(reservationId: Long): ReservationDTO


    /**
    Permissive: STAFF, FLEET MANAGER,
    CUSTOMER can only see their own reservations
     */
    fun getReservationsByCustomerId(customerId: Long, pageable: Pageable): Page<ReservationDTO>


    /**
    Permissive: CUSTOMER
     */
    fun createReservation(@Valid reservationDTO: ReservationCreateDTO): ReservationDTO

    /**
    Permissive: CUSTOMER
     */
    fun updateReservation(reservationId: Long, @Valid reservationDTO: ReservationUpdateDTO): ReservationDTO



    /**
    Permissive: STAFF
     */
    fun startHandoverVehicle(reservationId: Long, vehicleId: Long): ReservationDTO

    /**
    Permissive: CUSTOMER
     */
    fun pickedUpVehicleByCustomer(reservationId: Long): ReservationDTO

    /**
    Permissive: STAFF
     */
    fun returnVehicle(reservationId: Long, vehicleId: Long, returnVehicleDTO: ReturnVehicleDTO): ReturnReservationDTO

    /**
    Permissive: STAFF, CUSTOMER
     */
    fun cancelReservation(reservationId: Long, vehicleId: Long): ReservationDTO

    /**
     * Permissive: SYSTEM
     */
    fun cancelForMissedPickup(reservationId: Long, vehicleId: Long): ReservationDTO



    /**
    Permissive: STAFF, FLEET MANAGER,
     For extreme cases
     */
    fun deleteReservation(reservationId: Long)


    /**
     * For PayPal payment
     */
    fun setPaidReservation(reservationId: Long): ReservationDTO

    fun setDelay( reservationId: Long, delayMinutes: Long): MutableList<ReservationDTO>
}