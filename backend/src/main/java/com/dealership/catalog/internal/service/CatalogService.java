package com.dealership.catalog.internal.service;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.dto.SearchCriteria;
import com.dealership.catalog.internal.dto.SearchResult;
import java.util.List;

/**
 * Public catalog reads: search, detail and comparison.
 */
public interface CatalogService {

    String CACHE_NAME = "vehicle-listings";

    SearchResult search(SearchCriteria criteria);

    CatalogVehicle getVehicle(long id);

    List<CatalogVehicle> compare(List<Long> ids);
}
