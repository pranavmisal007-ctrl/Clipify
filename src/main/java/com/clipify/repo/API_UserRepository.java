package com.clipify.repo;

import com.clipify.model.API_User;
import com.clipify.model.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface API_UserRepository extends JpaRepository<API_User, Long> {

    @EntityGraph(attributePaths = {"user", "user.roles"})
    @Query("SELECT a FROM API_User a WHERE a.apiKey = :apiKey AND a.status = :status")
    Optional<API_User> findByApiKeyAndStatus(@Param("apiKey") String apiKey, @Param("status") Status status);
}
