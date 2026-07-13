package it.polito.wa2.g01.usermanagementservice.services

import it.polito.wa2.g01.usermanagementservice.dtos.StaffDTO

interface StaffService {
    fun createStaffUser(staffDTO: StaffDTO): StaffDTO
    fun updateStaffUser(id: Long, staffDTO: StaffDTO): StaffDTO
    fun deleteStaffUser(id: Long)
    fun getStaffByEmail(email: String): StaffDTO
}