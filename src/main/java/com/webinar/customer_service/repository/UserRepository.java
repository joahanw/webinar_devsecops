package com.webinar.customer_service.repository;

import com.webinar.customer_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
