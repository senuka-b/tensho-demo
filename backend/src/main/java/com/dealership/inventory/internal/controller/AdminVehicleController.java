package com.dealership.inventory.internal.controller;

import com.dealership.inventory.internal.dto.ChangeStatusRequest;
import com.dealership.inventory.internal.dto.CreateVehicleRequest;
import com.dealership.inventory.internal.dto.UpdateVehicleRequest;
import com.dealership.inventory.internal.dto.VehicleResponse;
import com.dealership.inventory.internal.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin write endpoints for vehicles. Updates carry the expected version for
 * optimistic locking; status changes go through the lifecycle endpoint, not
 * the general update.
 */
@RestController
@RequestMapping("/api/v1/admin/vehicles")
class AdminVehicleController {

    private final VehicleService service;

    AdminVehicleController(VehicleService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    VehicleResponse create(@Valid @RequestBody CreateVehicleRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    VehicleResponse update(@PathVariable Long id, @Valid @RequestBody UpdateVehicleRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    VehicleResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
        return service.changeStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
