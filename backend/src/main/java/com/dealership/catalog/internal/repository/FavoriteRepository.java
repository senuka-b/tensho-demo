package com.dealership.catalog.internal.repository;

import com.dealership.catalog.internal.dto.CatalogVehicle;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class FavoriteRepository {

    private final JdbcClient jdbc;

    FavoriteRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Idempotent — favoriting twice is a no-op. */
    public void add(long userId, long vehicleId) {
        jdbc.sql("""
                INSERT INTO favorite (user_id, vehicle_id) VALUES (:userId, :vehicleId)
                ON CONFLICT DO NOTHING
                """)
                .param("userId", userId)
                .param("vehicleId", vehicleId)
                .update();
    }

    public void remove(long userId, long vehicleId) {
        jdbc.sql("DELETE FROM favorite WHERE user_id = :userId AND vehicle_id = :vehicleId")
                .param("userId", userId)
                .param("vehicleId", vehicleId)
                .update();
    }

    public List<Long> findVehicleIds(long userId) {
        return jdbc.sql("SELECT vehicle_id FROM favorite WHERE user_id = :userId ORDER BY created_at DESC")
                .param("userId", userId)
                .query(Long.class)
                .list();
    }

    public List<CatalogVehicle> findVehicles(long userId) {
        return jdbc.sql("""
                SELECT v.id, vt.type_key, v.brand, v.model, v.year, v.price_cents,
                       v.status, v.attributes::text AS attributes, v.image_url, v.version
                  FROM favorite f
                  JOIN vehicle v ON v.id = f.vehicle_id
                  JOIN vehicle_type vt ON vt.id = v.type_id
                 WHERE f.user_id = :userId
                 ORDER BY f.created_at DESC
                """)
                .param("userId", userId)
                .query(FavoriteRepository::mapRow)
                .list();
    }

    public boolean vehicleExists(long vehicleId) {
        return jdbc.sql("SELECT EXISTS(SELECT 1 FROM vehicle WHERE id = :id)")
                .param("id", vehicleId)
                .query(Boolean.class)
                .single();
    }

    private static CatalogVehicle mapRow(ResultSet rs, int rowNum) throws SQLException {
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
