package io.allride.bulk_user_import.domain

interface EventBus {
    fun publish(event: FileUploadedEvent)
    fun subscribe(consumer: (FileUploadedEvent) -> Unit)
}
