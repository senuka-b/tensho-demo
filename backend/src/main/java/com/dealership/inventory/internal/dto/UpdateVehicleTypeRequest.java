package com.dealership.inventory.internal.dto;

import com.dealership.inventory.AttributeDef;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public record UpdateVehicleTypeRequest(
        @NotEmpty Map<String, String> labels,
        @NotNull List<AttributeDef> attributeSchema) {
}
