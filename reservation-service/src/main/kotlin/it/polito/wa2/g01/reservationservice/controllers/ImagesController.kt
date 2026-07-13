package it.polito.wa2.g01.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.io.IOException


@RestController
@Tag(name="Images", description = "Endpoints for managing images")
class ImageController {

    private val logger = LoggerFactory.getLogger(ImageController::class.java)

    @Operation(
        summary = "Get an image by name",
        description = "Retrieves an image from the static assets directory given its filename."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Image retrieved successfully"),
            ApiResponse(responseCode = "404", description = "Image not found or not readable"),
            ApiResponse(responseCode = "500", description = "Internal server error while retrieving the image")
        ]
    )
    @GetMapping("/images/{imageName}")
    fun getImage(@PathVariable imageName: String): ResponseEntity<Resource> {

        logger.info("[getImage] Attempting to retrieve image '{}'", imageName)

        try {
            val image: Resource = ClassPathResource("static/assets/$imageName")

            if (!image.exists() || !image.isReadable) {
                logger.warn("[getImage] Image '{}' not found or not readable", imageName)
                return ResponseEntity.notFound().build()
            }

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "image/jpeg")
                .body(image)
                .also {
                    logger.info("[getImage] Successfully retrieved image '{}'", imageName)
                }
        } catch (ex: IOException) {
            logger.error("[getImage] I/O error while retrieving image '{}'", imageName, ex)
            return ResponseEntity.internalServerError().build()
        } catch (e: Exception) {
            logger.error("[getImage] Unexpected error while retrieving image '{}'", imageName, e)
            return ResponseEntity.notFound().build()
        }
    }
}
