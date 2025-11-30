package io.allride.bulk_user_import.infra

import io.allride.bulk_user_import.domain.User
import io.allride.bulk_user_import.domain.UserRepository
import org.springframework.stereotype.Repository
import java.util.concurrent.CopyOnWriteArrayList

@Repository
class InMemoryUserRepository : UserRepository {

    private val users = CopyOnWriteArrayList<User>()

    override fun save(user: User) {
        users.add(user)
    }

    override fun findAll(): List<User> {
        return users.toList()
    }
}
