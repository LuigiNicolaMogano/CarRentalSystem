package it.polito.wa2.g01

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class GpsTrackingApp

fun main(args: Array<String>) {
    runApplication<GpsTrackingApp>(*args)
}
