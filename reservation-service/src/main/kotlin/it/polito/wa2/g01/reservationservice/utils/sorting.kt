package it.polito.wa2.g01.reservationservice.utils

import org.springframework.data.domain.Sort

fun parseSort(sort: String): Pair<String, Sort.Direction> {
    val sortOrder = sort.split(",")
    val sortBy = sortOrder[0]
    val direction = if (sortOrder.size > 1 && sortOrder[1].equals("desc", ignoreCase = true)) {
        Sort.Direction.DESC
    } else {
        Sort.Direction.ASC
    }
    return Pair(sortBy, direction)
}
