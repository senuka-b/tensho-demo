package com.dealership.inventory.internal.entity;

import com.dealership.inventory.AttributeDef;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "vehicle_type")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class VehicleType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_key", nullable = false, unique = true, length = 50)
    private String typeKey;

    @Setter
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, String> labels;

    @Setter
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attribute_schema", nullable = false)
    private List<AttributeDef> attributeSchema;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public VehicleType(String typeKey, Map<String, String> labels, List<AttributeDef> attributeSchema) {
        this.typeKey = typeKey;
        this.labels = labels;
        this.attributeSchema = attributeSchema;
    }
}
