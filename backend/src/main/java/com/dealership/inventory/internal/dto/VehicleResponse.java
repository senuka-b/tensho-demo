package com.dealership.inventory.internal.dto;

import com.dealership.inventory.internal.entity.Vehicle;
import java.time.OffsetDateTime;
import java.util.Map;

public record VehicleResponse(
        Long id,
        String typeKey,
        String brand,
        String model,
        int year,
        long priceCents,
        String status,
        Map<String, Object> attributes,
        String imageUrl,
        long version,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getType().getTypeKey(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getPriceCents(),
                vehicle.getStatus().name(),
                vehicle.getAttributes(),
                vehicle.getImageUrl(),
                vehicle.getVersion(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt());
    }
}
