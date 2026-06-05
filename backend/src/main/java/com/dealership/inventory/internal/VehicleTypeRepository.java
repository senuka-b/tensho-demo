package com.dealership.inventory.internal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface VehicleTypeRepository extends JpaRepository<VehicleType, Long> {

    Optional<VehicleType> findByTypeKey(String typeKey);

    boolean existsByTypeKey(String typeKey);
}
