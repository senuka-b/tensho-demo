package com.dealership.inventory.internal.repository;

import com.dealership.inventory.internal.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
