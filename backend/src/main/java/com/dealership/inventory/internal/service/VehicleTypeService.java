package com.dealership.inventory.internal.service;

import com.dealership.inventory.AttributeDef;
import com.dealership.inventory.InventoryApi;
import com.dealership.inventory.VehicleTypeInfo;
import java.util.List;
import java.util.Map;

/**
 * Vehicle-type registry operations: the published reads of {@link InventoryApi}
 * plus the module-internal admin writes.
 */
public interface VehicleTypeService extends InventoryApi {

    String CACHE_NAME = "vehicle-types";

    VehicleTypeInfo create(String typeKey, Map<String, String> labels, List<AttributeDef> attributeSchema);

    VehicleTypeInfo update(Long id, Map<String, String> labels, List<AttributeDef> attributeSchema);

    void delete(Long id);
}
