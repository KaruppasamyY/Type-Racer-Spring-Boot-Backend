package com.typeracer.typeracer.repository;

import com.typeracer.typeracer.model.Users;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsersRepository extends JpaRepository<Users, Long> {
    @Query ("select u from Users u where u.user_name = :username")
    Optional<Users> findForLogin(@Param("username") String username);
}
