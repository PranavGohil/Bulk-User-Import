package io.allride.bulk_user_import.domain

interface UserRepository {
    fun save(user: User)
    fun findAll(): List<User>
}
