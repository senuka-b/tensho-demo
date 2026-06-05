package com.dealership.inventory.internal.service;

import com.dealership.inventory.AttributeDef;
import com.dealership.inventory.InventoryApi;
import com.dealership.inventory.VehicleTypeInfo;
import com.dealership.inventory.internal.entity.VehicleType;
import com.dealership.inventory.internal.repository.VehicleTypeRepository;
import com.dealership.inventory.internal.validation.AttributeSchemaValidator;
import com.dealership.shared.ConflictException;
import com.dealership.shared.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Owns vehicle-type reads and writes. The full type list is cached (it backs
 * every catalog page render) and evicted directly on writes so a newly added
 * type is visible immediately.
 */
@Service
@Transactional
public class VehicleTypeService implements InventoryApi {

    public static final String CACHE_NAME = "vehicle-types";

    private final VehicleTypeRepository repository;
    private final AttributeSchemaValidator validator;

    VehicleTypeService(VehicleTypeRepository repository, AttributeSchemaValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(CACHE_NAME)
    public List<VehicleTypeInfo> getAllVehicleTypes() {
        return repository.findAll().stream().map(this::toInfo).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VehicleTypeInfo> findVehicleType(String typeKey) {
        return repository.findByTypeKey(typeKey).map(this::toInfo);
    }

    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public VehicleTypeInfo create(String typeKey, Map<String, String> labels, List<AttributeDef> attributeSchema) {
        validator.validateTypeLabels(labels);
        validator.validate(attributeSchema);
        if (repository.existsByTypeKey(typeKey)) {
            throw new ConflictException("Vehicle type '" + typeKey + "' already exists");
        }
        VehicleType saved = repository.save(new VehicleType(typeKey, labels, attributeSchema));
        return toInfo(saved);
    }

    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public VehicleTypeInfo update(Long id, Map<String, String> labels, List<AttributeDef> attributeSchema) {
        validator.validateTypeLabels(labels);
        validator.validate(attributeSchema);
        VehicleType type = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle type " + id + " does not exist"));
        type.setLabels(labels);
        type.setAttributeSchema(attributeSchema);
        return toInfo(type);
    }

    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public void delete(Long id) {
        VehicleType type = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle type " + id + " does not exist"));
        repository.delete(type);
        repository.flush(); // surface FK violations here, mapped to 409 by the shared handler
    }

    private VehicleTypeInfo toInfo(VehicleType type) {
        return new VehicleTypeInfo(
                type.getId(),
                type.getTypeKey(),
                type.getLabels(),
                type.getAttributeSchema(),
                type.getCreatedAt());
    }
}
