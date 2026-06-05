package com.dealership.catalog.internal.controller;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.service.FavoriteService;
import com.dealership.identity.UserPrincipal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * A customer's saved vehicles. All endpoints require authentication; the
 * user comes from the JWT cookie principal.
 */
@RestController
@RequestMapping("/api/v1/favorites")
class FavoriteController {

    private final FavoriteService service;

    FavoriteController(FavoriteService service) {
        this.service = service;
    }

    @GetMapping
    List<CatalogVehicle> list(@AuthenticationPrincipal UserPrincipal principal) {
        return service.vehicles(principal.id());
    }

    @GetMapping("/ids")
    List<Long> ids(@AuthenticationPrincipal UserPrincipal principal) {
        return service.ids(principal.id());
    }

    @PutMapping("/{vehicleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void add(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long vehicleId) {
        service.add(principal.id(), vehicleId);
    }

    @DeleteMapping("/{vehicleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@AuthenticationPrincipal UserPrincipal principal, @PathVariable long vehicleId) {
        service.remove(principal.id(), vehicleId);
    }
}
