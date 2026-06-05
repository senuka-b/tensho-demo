package com.dealership.inventory;

import java.util.List;
import java.util.Optional;

/**
 * Published API of the inventory module. Other modules read vehicle types
 * through this interface only — never through internal types.
 */
public interface InventoryApi {

    List<VehicleTypeInfo> getAllVehicleTypes();

    Optional<VehicleTypeInfo> findVehicleType(String typeKey);
}
