package tech.mk.securityApi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.mk.securityApi.entity.Users;

public interface UsersRepository extends JpaRepository<Users, Long> {
    Users findByUsername(String username);
}
