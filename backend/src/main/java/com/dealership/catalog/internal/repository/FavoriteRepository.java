package com.dealership.catalog.internal.repository;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import java.util.List;

/**
 * A customer's saved vehicles.
 */
public interface FavoriteRepository {

    /** Idempotent — favoriting twice is a no-op. */
    void add(long userId, long vehicleId);

    void remove(long userId, long vehicleId);

    List<Long> findVehicleIds(long userId);

    List<CatalogVehicle> findVehicles(long userId);

    boolean vehicleExists(long vehicleId);
}
