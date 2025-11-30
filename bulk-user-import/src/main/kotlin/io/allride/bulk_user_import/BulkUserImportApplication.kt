package io.allride.bulk_user_import

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class BulkUserImportApplication

fun main(args: Array<String>) {
	runApplication<BulkUserImportApplication>(*args)
}
