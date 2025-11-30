package io.allride.bulk_user_import.infra

import io.allride.bulk_user_import.domain.EventBus
import io.allride.bulk_user_import.domain.FileUploadedEvent
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import java.util.concurrent.BlockingQueue
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.CopyOnWriteArrayList

@Component
class InMemoryEventBus : EventBus {

    // Queue of events to processed
    private val queue: BlockingQueue<FileUploadedEvent> = LinkedBlockingQueue()

    // List of subscribers
    private val subscribers = CopyOnWriteArrayList<(FileUploadedEvent) -> Unit>()

    override fun publish(event: FileUploadedEvent) {
        queue.put(event)
    }

    override fun subscribe(consumer: (FileUploadedEvent) -> Unit) {
        subscribers.add(consumer)
    }

    @PostConstruct
    fun startDispatcher() {
        // Start background thread that dispatches events
        val dispatcherThread = Thread {
            while (true) {
                try {
                    val event = queue.take() // waits until an event is available
                    subscribers.forEach { handler ->
                        handler(event)
                    }
                } catch (ex: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                }
            }
        }
        dispatcherThread.isDaemon = true
        dispatcherThread.start()
    }
}
