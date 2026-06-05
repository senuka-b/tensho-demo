package com.dealership.inventory.internal.service;

import com.dealership.inventory.internal.dto.CreateVehicleRequest;
import com.dealership.inventory.internal.dto.UpdateVehicleRequest;
import com.dealership.inventory.internal.dto.VehicleResponse;
import com.dealership.inventory.internal.entity.VehicleStatus;

/**
 * Vehicle write operations: schema-validated CRUD and lifecycle transitions.
 */
public interface VehicleService {

    VehicleResponse create(CreateVehicleRequest request);

    VehicleResponse update(Long id, UpdateVehicleRequest request);

    VehicleResponse changeStatus(Long id, VehicleStatus target);

    void delete(Long id);
}
