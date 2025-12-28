package com.pmds2.oneonone.repository;

import com.pmds2.oneonone.entity.User;
import com.pmds2.oneonone.entity.UserId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, UserId> {
    Optional<User> findByEmailId(String emailId);
    List<User> findByNameContainingIgnoreCase(String name);
}

