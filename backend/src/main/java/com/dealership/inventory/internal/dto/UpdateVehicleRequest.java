package com.dealership.inventory.internal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Map;

public record UpdateVehicleRequest(
        @NotNull Long version,
        @NotBlank String brand,
        @NotBlank String model,
        @Min(1950) @Max(2100) int year,
        @Positive long priceCents,
        Map<String, Object> attributes,
        String imageUrl) {

    public UpdateVehicleRequest {
        attributes = attributes == null ? Map.of() : attributes;
    }
}
