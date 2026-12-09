package com.zapasok.repository;

import java.util.Optional;

import com.zapasok.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByCanonicalUsername(String canonicalUsername);

	Optional<AppUser> findByEmailIgnoreCase(String email);

}
