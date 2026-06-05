package com.dealership.inventory.internal.dto;

import com.dealership.inventory.internal.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull VehicleStatus status) {
}
