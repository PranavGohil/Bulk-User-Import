package io.allride.bulk_user_import.api

import io.allride.bulk_user_import.domain.EventBus
import io.allride.bulk_user_import.domain.FileUploadedEvent
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.UUID

@RestController
@RequestMapping("/api")
class UploadController(
    private val eventBus: EventBus
) {

    private val logger = LoggerFactory.getLogger(UploadController::class.java)
    private val uploadDir: Path = Paths.get("uploads")

    @PostMapping("/upload")
    fun uploadFile(@RequestParam("file") file: MultipartFile): ResponseEntity<Map<String, String>> {
        if (file.isEmpty) {
            return ResponseEntity.badRequest().body(mapOf("message" to "No file provided"))
        }

        try {
            // Ensure upload directory exists
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir)
            }

            val originalFilename = file.originalFilename ?: "users.csv"
            val extension = if (originalFilename.contains(".")) {
                originalFilename.substringAfterLast(".")
            } else {
                "csv"
            }

            val newFileName = "${UUID.randomUUID()}.$extension"
            val targetPath = uploadDir.resolve(newFileName)

            // Save file to disk
            Files.copy(file.inputStream, targetPath)

            logger.info("File uploaded and saved to {}", targetPath.toAbsolutePath().toString())

            // Publish event so CsvProcessingService can process it
            eventBus.publish(FileUploadedEvent(targetPath.toAbsolutePath().toString()))

            return ResponseEntity.ok(
                mapOf(
                    "message" to "File uploaded successfully, processing started",
                    "path" to targetPath.toAbsolutePath().toString()
                )
            )
        } catch (ex: Exception) {
            logger.error("Error while uploading file", ex)
            return ResponseEntity.internalServerError()
                .body(mapOf("message" to "File upload failed"))
        }
    }
}
