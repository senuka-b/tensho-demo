package com.dealership.inventory.internal;

import com.dealership.inventory.AttributeDef;
import com.dealership.inventory.VehicleTypeInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin write endpoints for the type registry. Adding a vehicle type here is
 * all it takes for it to appear across the catalog — no code change.
 */
@RestController
@RequestMapping("/api/v1/admin/vehicle-types")
class AdminVehicleTypeController {

    private final VehicleTypeService service;

    AdminVehicleTypeController(VehicleTypeService service) {
        this.service = service;
    }

    record CreateVehicleTypeRequest(
            @NotBlank @Pattern(regexp = "^[a-z][a-z0-9-]{0,49}$",
                    message = "must be kebab-case, e.g. 'electric-car'") String typeKey,
            @NotEmpty Map<String, String> labels,
            @NotNull List<AttributeDef> attributeSchema) {
    }

    record UpdateVehicleTypeRequest(
            @NotEmpty Map<String, String> labels,
            @NotNull List<AttributeDef> attributeSchema) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    VehicleTypeInfo create(@Valid @RequestBody CreateVehicleTypeRequest request) {
        return service.create(request.typeKey(), request.labels(), request.attributeSchema());
    }

    @PutMapping("/{id}")
    VehicleTypeInfo update(@PathVariable Long id, @Valid @RequestBody UpdateVehicleTypeRequest request) {
        return service.update(id, request.labels(), request.attributeSchema());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
