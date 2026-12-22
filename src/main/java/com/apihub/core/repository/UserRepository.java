package com.apihub.core.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.apihub.core.entity.User;

/*
 * User →  batata hai ki Kis Entity ke saath kaam karna hai.
*  Long →  User ka ID kis data type ka hai.
* JpaRepository → Ready-made database operations provide karta hai.*/

public interface UserRepository extends JpaRepository<User, Long>{
   boolean existsByEmail(String Email);
   Optional<User>findByEmail(String Email);
}
