package com.projet.parking.repository;

import com.projet.parking.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Page<Vehicle> findByImmatriculationContainingIgnoreCase(String immatriculation, Pageable pageable);
    Optional<Vehicle> findByImmatriculationIgnoreCase(String immatriculation);
    long countByProprietaireId(Long userId);
}
