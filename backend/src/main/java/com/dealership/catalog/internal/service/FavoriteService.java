package com.dealership.catalog.internal.service;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.repository.FavoriteRepository;
import com.dealership.shared.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FavoriteService {

    private final FavoriteRepository repository;

    FavoriteService(FavoriteRepository repository) {
        this.repository = repository;
    }

    public void add(long userId, long vehicleId) {
        if (!repository.vehicleExists(vehicleId)) {
            throw new NotFoundException("Vehicle " + vehicleId + " does not exist");
        }
        repository.add(userId, vehicleId);
    }

    public void remove(long userId, long vehicleId) {
        repository.remove(userId, vehicleId);
    }

    @Transactional(readOnly = true)
    public List<Long> ids(long userId) {
        return repository.findVehicleIds(userId);
    }

    @Transactional(readOnly = true)
    public List<CatalogVehicle> vehicles(long userId) {
        return repository.findVehicles(userId);
    }
}
