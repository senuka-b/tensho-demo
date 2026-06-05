package com.dealership.inventory.internal.dto;

import com.dealership.inventory.AttributeDef;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;

public record CreateVehicleTypeRequest(
        @NotBlank @Pattern(regexp = "^[a-z][a-z0-9-]{0,49}$",
                message = "must be kebab-case, e.g. 'electric-car'") String typeKey,
        @NotEmpty Map<String, String> labels,
        @NotNull List<AttributeDef> attributeSchema) {
}
