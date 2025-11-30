package io.allride.bulk_user_import.service

import io.allride.bulk_user_import.domain.EventBus
import io.allride.bulk_user_import.domain.FileUploadedEvent
import io.allride.bulk_user_import.domain.User
import io.allride.bulk_user_import.domain.UserRepository
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.io.BufferedReader
import java.io.File
import java.io.FileReader

@Service
class CsvProcessingService(
    private val eventBus: EventBus,
    private val userRepository: UserRepository
) {

    private val logger = LoggerFactory.getLogger(CsvProcessingService::class.java)

    @PostConstruct
    fun subscribeToEvents() {
        // When the app starts, we subscribe to FileUploadedEvent
        eventBus.subscribe { event ->
            processFile(event.filePath)
        }
    }

    fun processFile(filePath: String) {
        logger.info("Starting to process CSV file at path: {}", filePath)

        val file = File(filePath)
        if (!file.exists()) {
            logger.error("File does not exist: {}", filePath)
            return
        }

        BufferedReader(FileReader(file)).use { reader ->
            var lineNumber = 0
            reader.lineSequence()
                .forEach { line ->
                    lineNumber++

                    // Skip header (first line)
                    if (lineNumber == 1) {
                        return@forEach
                    }

                    if (line.isBlank()) {
                        return@forEach
                    }

                    val parts = line.split(",")

                    if (parts.size < 4) {
                        logger.error("Invalid CSV line at {}: '{}'", lineNumber, line)
                        return@forEach
                    }

                    val id = parts[0].trim()
                    val firstName = parts[1].trim()
                    val lastName = parts[2].trim()
                    val email = parts[3].trim()

                    if (id.isEmpty() || email.isEmpty()) {
                        logger.error("Missing required fields at line {}: '{}'", lineNumber, line)
                        return@forEach
                    }

                    val user = User(
                        id = id,
                        firstName = firstName,
                        lastName = lastName,
                        email = email
                    )

                    userRepository.save(user)
                }
        }

        logger.info("Finished processing CSV file at path: {}", filePath)
    }
}
