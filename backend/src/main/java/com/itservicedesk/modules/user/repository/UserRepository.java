package com.itservicedesk.modules.user.repository;

import com.itservicedesk.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE UPPER(r.code) = UPPER(:roleCode) AND (:status IS NULL OR UPPER(u.status) = UPPER(:status))")
    List<User> findByRoleCodeAndOptionalStatus(@Param("roleCode") String roleCode, @Param("status") String status);
}
