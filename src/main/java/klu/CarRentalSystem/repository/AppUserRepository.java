package klu.CarRentalSystem.repository;

import java.util.Optional;

import klu.CarRentalSystem.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);
}
