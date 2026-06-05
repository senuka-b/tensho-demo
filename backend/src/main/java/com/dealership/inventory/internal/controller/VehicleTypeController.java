package com.dealership.inventory.internal.controller;

import com.dealership.inventory.VehicleTypeInfo;
import com.dealership.inventory.internal.service.VehicleTypeService;
import com.dealership.shared.NotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public read endpoints. The type list drives the frontend's dynamic filters
 * and admin forms.
 */
@RestController
@RequestMapping("/api/v1/vehicle-types")
class VehicleTypeController {

    private final VehicleTypeService service;

    VehicleTypeController(VehicleTypeService service) {
        this.service = service;
    }

    @GetMapping
    List<VehicleTypeInfo> getAll() {
        return service.getAllVehicleTypes();
    }

    @GetMapping("/{typeKey}")
    VehicleTypeInfo getByKey(@PathVariable String typeKey) {
        return service.findVehicleType(typeKey)
                .orElseThrow(() -> new NotFoundException("Vehicle type '" + typeKey + "' does not exist"));
    }
}
