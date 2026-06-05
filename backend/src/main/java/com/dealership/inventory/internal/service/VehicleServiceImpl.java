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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Owns vehicle writes. Every write validates the JSONB attributes against the
 * vehicle type's schema; updates are guarded by optimistic locking; status
 * changes follow the inventory lifecycle.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicles;
    private final VehicleTypeRepository types;
    private final VehicleAttributeValidator attributeValidator;

    @Override
    public VehicleResponse create(CreateVehicleRequest request) {
        VehicleType type = types.findByTypeKey(request.typeKey())
                .orElseThrow(() -> new ValidationException(
                        "Unknown vehicle type '" + request.typeKey() + "'",
                        Map.of("typeKey", "unknown vehicle type")));
        attributeValidator.validate(type.getAttributeSchema(), request.attributes());
        Vehicle saved = vehicles.save(new Vehicle(type, request.brand(), request.model(),
                request.year(), request.priceCents(), request.attributes(), request.imageUrl()));
        log.info("Created vehicle {} ({} {})", saved.getId(), saved.getBrand(), saved.getModel());
        return VehicleResponse.from(saved);
    }

    @Override
    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = load(id);
        if (vehicle.getVersion() != request.version()) {
            log.warn("Optimistic lock conflict on vehicle {}: expected version {}, found {}",
                    id, request.version(), vehicle.getVersion());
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

    @Override
    public VehicleResponse changeStatus(Long id, VehicleStatus target) {
        Vehicle vehicle = load(id);
        if (!vehicle.getStatus().canTransitionTo(target)) {
            log.warn("Rejected status transition {} -> {} for vehicle {}",
                    vehicle.getStatus(), target, id);
            throw new ConflictException(
                    "Cannot change status from " + vehicle.getStatus() + " to " + target);
        }
        vehicle.setStatus(target);
        vehicles.flush();
        return VehicleResponse.from(vehicle);
    }

    @Override
    public void delete(Long id) {
        Vehicle vehicle = load(id);
        vehicles.delete(vehicle);
        vehicles.flush(); // surface FK violations here, mapped to 409 by the shared handler
        log.info("Deleted vehicle {}", id);
    }

    private Vehicle load(Long id) {
        return vehicles.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle " + id + " does not exist"));
    }
}
