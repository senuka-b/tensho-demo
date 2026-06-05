package com.dealership.catalog.internal.service;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.repository.FavoriteRepository;
import com.dealership.shared.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository repository;

    @Override
    public void add(long userId, long vehicleId) {
        if (!repository.vehicleExists(vehicleId)) {
            throw new NotFoundException("Vehicle " + vehicleId + " does not exist");
        }
        repository.add(userId, vehicleId);
    }

    @Override
    public void remove(long userId, long vehicleId) {
        repository.remove(userId, vehicleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> ids(long userId) {
        return repository.findVehicleIds(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CatalogVehicle> vehicles(long userId) {
        return repository.findVehicles(userId);
    }
}
