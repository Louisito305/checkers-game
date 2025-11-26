package com.louis.checkersgame;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring automatically implements all basic CRUD methods!
    // save(), findById(), findAll(), delete(), etc.

    // You can also add custom queries:
    User findByUsername(String username);
}