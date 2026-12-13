package com.projet.parking.repository;

import com.projet.parking.entity.ParkingUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ParkingUserRepository extends JpaRepository<ParkingUser, Long> {
    Page<ParkingUser> findByNomContainingIgnoreCase(String nom, Pageable pageable);
    Optional<ParkingUser> findByEmailIgnoreCase(String email);
}
