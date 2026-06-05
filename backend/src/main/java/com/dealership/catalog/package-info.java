/**
 * Catalog module — the public read side: vehicle search, filtering, comparison.
 * Reads via hand-written SQL (JdbcClient) for the search hot path and caches
 * with Caffeine. Depends on the inventory module's published API only.
 */
package com.dealership.catalog;
