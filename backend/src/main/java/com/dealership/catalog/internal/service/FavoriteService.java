package com.dealership.catalog.internal.service;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import java.util.List;

/**
 * A customer's saved vehicles.
 */
public interface FavoriteService {

    void add(long userId, long vehicleId);

    void remove(long userId, long vehicleId);

    List<Long> ids(long userId);

    List<CatalogVehicle> vehicles(long userId);
}
