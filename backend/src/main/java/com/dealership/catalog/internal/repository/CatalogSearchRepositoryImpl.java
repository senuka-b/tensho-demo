package com.dealership.catalog.internal.repository;

import com.dealership.catalog.internal.dto.AttrCondition;
import com.dealership.catalog.internal.dto.CatalogVehicle;
import com.dealership.catalog.internal.dto.SearchCriteria;
import com.dealership.catalog.internal.dto.SearchResult;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * The catalog's search hot path, written as SQL via JdbcClient rather than
 * through the ORM: dynamic filter composition over JSONB needs control of the
 * generated query. JSON keys and values are always bound as parameters.
 */
@Repository
@RequiredArgsConstructor
public class CatalogSearchRepositoryImpl implements CatalogSearchRepository {

    private static final String SELECT = """
            SELECT v.id, vt.type_key, v.brand, v.model, v.year, v.price_cents,
                   v.status, v.attributes::text AS attributes, v.image_url, v.version
              FROM vehicle v
              JOIN vehicle_type vt ON vt.id = v.type_id
            """;

    private static final String COUNT = """
            SELECT COUNT(*)
              FROM vehicle v
              JOIN vehicle_type vt ON vt.id = v.type_id
            """;

    private static final Map<String, String> SORTS = Map.of(
            "price_asc", "v.price_cents ASC",
            "price_desc", "v.price_cents DESC",
            "year_asc", "v.year ASC",
            "year_desc", "v.year DESC",
            "created_desc", "v.created_at DESC");

    private final JdbcClient jdbc;

    @Override
    public SearchResult search(SearchCriteria criteria, List<AttrCondition> attrConditions) {
        List<String> where = new ArrayList<>();
        Map<String, Object> params = new LinkedHashMap<>();

        if (criteria.type() != null) {
            where.add("vt.type_key = :type");
            params.put("type", criteria.type());
        }
        if (criteria.q() != null && !criteria.q().isBlank()) {
            where.add("(v.brand ILIKE :q OR v.model ILIKE :q)");
            params.put("q", "%" + criteria.q() + "%");
        }
        if (criteria.status() != null) {
            where.add("v.status = :status");
            params.put("status", criteria.status());
        }
        if (criteria.priceMin() != null) {
            where.add("v.price_cents >= :priceMin");
            params.put("priceMin", criteria.priceMin());
        }
        if (criteria.priceMax() != null) {
            where.add("v.price_cents <= :priceMax");
            params.put("priceMax", criteria.priceMax());
        }

        int i = 0;
        for (AttrCondition condition : attrConditions) {
            String k = "k" + i;
            String v = "v" + i;
            where.add(switch (condition.op()) {
                case EQ_TEXT -> "v.attributes->>:%s = :%s".formatted(k, v);
                case EQ_NUMBER -> "(v.attributes->>:%s)::numeric = :%s".formatted(k, v);
                case EQ_BOOLEAN -> "(v.attributes->>:%s)::boolean = :%s".formatted(k, v);
                case GTE -> "(v.attributes->>:%s)::numeric >= :%s".formatted(k, v);
                case LTE -> "(v.attributes->>:%s)::numeric <= :%s".formatted(k, v);
            });
            params.put(k, condition.key());
            params.put(v, condition.value());
            i++;
        }

        String whereSql = where.isEmpty() ? "" : " WHERE " + String.join(" AND ", where);
        String sortKey = Optional.ofNullable(criteria.sort()).orElse("created_desc");
        String orderSql = " ORDER BY " + SORTS.getOrDefault(sortKey, SORTS.get("created_desc"));

        long total = jdbc.sql(COUNT + whereSql)
                .params(params)
                .query(Long.class)
                .single();

        List<CatalogVehicle> items = jdbc.sql(SELECT + whereSql + orderSql + " LIMIT :limit OFFSET :offset")
                .params(params)
                .param("limit", criteria.size())
                .param("offset", (long) criteria.page() * criteria.size())
                .query(CatalogSearchRepositoryImpl::mapRow)
                .list();

        int totalPages = (int) Math.ceil((double) total / criteria.size());
        return new SearchResult(items, criteria.page(), criteria.size(), total, totalPages);
    }

    @Override
    public Optional<CatalogVehicle> findById(long id) {
        return jdbc.sql(SELECT + " WHERE v.id = :id")
                .param("id", id)
                .query(CatalogSearchRepositoryImpl::mapRow)
                .optional();
    }

    @Override
    public List<CatalogVehicle> findByIds(List<Long> ids) {
        return jdbc.sql(SELECT + " WHERE v.id IN (:ids)")
                .param("ids", ids)
                .query(CatalogSearchRepositoryImpl::mapRow)
                .list();
    }

    static CatalogVehicle mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new CatalogVehicle(
                rs.getLong("id"),
                rs.getString("type_key"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getInt("year"),
                rs.getLong("price_cents"),
                rs.getString("status"),
                rs.getString("attributes"),
                rs.getString("image_url"),
                rs.getLong("version"));
    }
}
