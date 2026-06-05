package com.dealership.catalog.internal.repository;

import com.dealership.catalog.internal.dto.AttrCondition;
import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.dto.SearchCriteria;
import com.dealership.catalog.internal.dto.SearchResult;
import java.util.List;
import java.util.Optional;

/**
 * The catalog's read access: dynamic search over JSONB, detail and bulk reads.
 */
public interface CatalogSearchRepository {

    SearchResult search(SearchCriteria criteria, List<AttrCondition> attrConditions);

    Optional<CatalogVehicle> findById(long id);

    List<CatalogVehicle> findByIds(List<Long> ids);
}
