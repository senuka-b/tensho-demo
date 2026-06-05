package com.dealership.inventory.internal.repository;

import com.dealership.inventory.internal.entity.VehicleType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleTypeRepository extends JpaRepository<VehicleType, Long> {

    Optional<VehicleType> findByTypeKey(String typeKey);

    boolean existsByTypeKey(String typeKey);
}
