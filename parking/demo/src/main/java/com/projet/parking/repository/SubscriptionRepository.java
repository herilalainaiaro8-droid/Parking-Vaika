package com.projet.parking.repository;

import com.projet.parking.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.LocalDate;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long>, JpaSpecificationExecutor<Subscription> {
    List<Subscription> findByVehicleIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long vehicleId, LocalDate today1, LocalDate today2);
}
