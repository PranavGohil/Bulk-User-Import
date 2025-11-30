package io.allride.bulk_user_import.api

import io.allride.bulk_user_import.domain.User
import io.allride.bulk_user_import.domain.UserRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userRepository: UserRepository
) {

    @GetMapping
    fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }
}
