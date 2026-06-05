package com.dealership.inventory.internal.service;

import com.dealership.inventory.internal.dto.CreateVehicleRequest;
import com.dealership.inventory.internal.dto.UpdateVehicleRequest;
import com.dealership.inventory.internal.dto.VehicleResponse;
import com.dealership.inventory.internal.entity.Vehicle;
import com.dealership.inventory.internal.entity.VehicleStatus;
import com.dealership.inventory.internal.entity.VehicleType;
import com.dealership.inventory.internal.repository.VehicleRepository;
import com.dealership.inventory.internal.repository.VehicleTypeRepository;
import com.dealership.inventory.internal.validation.VehicleAttributeValidator;
import com.dealership.shared.ConflictException;
import com.dealership.shared.NotFoundException;
import com.dealership.shared.ValidationException;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Owns vehicle writes. Every write validates the JSONB attributes against the
 * vehicle type's schema; updates are guarded by optimistic locking; status
 * changes follow the inventory lifecycle.
 */
@Service
@Transactional
public class VehicleService {

    private final VehicleRepository vehicles;
    private final VehicleTypeRepository types;
    private final VehicleAttributeValidator attributeValidator;

    VehicleService(VehicleRepository vehicles, VehicleTypeRepository types,
            VehicleAttributeValidator attributeValidator) {
        this.vehicles = vehicles;
        this.types = types;
        this.attributeValidator = attributeValidator;
    }

    public VehicleResponse create(CreateVehicleRequest request) {
        VehicleType type = types.findByTypeKey(request.typeKey())
                .orElseThrow(() -> new ValidationException(
                        "Unknown vehicle type '" + request.typeKey() + "'",
                        Map.of("typeKey", "unknown vehicle type")));
        attributeValidator.validate(type.getAttributeSchema(), request.attributes());
        Vehicle saved = vehicles.save(new Vehicle(type, request.brand(), request.model(),
                request.year(), request.priceCents(), request.attributes(), request.imageUrl()));
        return VehicleResponse.from(saved);
    }

    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = load(id);
        if (vehicle.getVersion() != request.version()) {
            throw new ConflictException(
                    "Vehicle " + id + " was modified by someone else — reload and retry");
        }
        attributeValidator.validate(vehicle.getType().getAttributeSchema(), request.attributes());
        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setPriceCents(request.priceCents());
        vehicle.setAttributes(request.attributes());
        vehicle.setImageUrl(request.imageUrl());
        vehicles.flush(); // bump the @Version within this transaction
        return VehicleResponse.from(vehicle);
    }

    public VehicleResponse changeStatus(Long id, VehicleStatus target) {
        Vehicle vehicle = load(id);
        if (!vehicle.getStatus().canTransitionTo(target)) {
            throw new ConflictException(
                    "Cannot change status from " + vehicle.getStatus() + " to " + target);
        }
        vehicle.setStatus(target);
        vehicles.flush();
        return VehicleResponse.from(vehicle);
    }

    public void delete(Long id) {
        Vehicle vehicle = load(id);
        vehicles.delete(vehicle);
        vehicles.flush(); // surface FK violations here, mapped to 409 by the shared handler
    }

    private Vehicle load(Long id) {
        return vehicles.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle " + id + " does not exist"));
    }
}
