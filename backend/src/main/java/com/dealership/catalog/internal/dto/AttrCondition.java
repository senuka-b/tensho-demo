package com.dealership.catalog.internal.dto;

/**
 * One validated attribute filter, ready for SQL generation. Both the JSON key
 * and the value are bound as statement parameters — never concatenated.
 */
public record AttrCondition(String key, Op op, Object value) {

    public enum Op {
        EQ_TEXT,
        EQ_NUMBER,
        EQ_BOOLEAN,
        GTE,
        LTE
    }
}
