/**
 * Inventory module — owns vehicle types (the attribute-schema registry) and vehicles.
 * All writes to inventory data happen here. Other modules consume the published API
 * exposed at this package level; implementation lives in {@code internal}.
 */
package com.dealership.inventory;
