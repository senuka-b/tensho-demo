-- Seed the two launch vehicle types. Their attribute schemas are data:
-- adding a third type later is an INSERT (or an admin-UI action), not a migration.

INSERT INTO vehicle_type (type_key, labels, attribute_schema) VALUES
(
  'electric-car',
  '{"en": "Electric Car", "de": "Elektroauto"}',
  '[
    {"key": "range_km",          "type": "number",  "unit": "km",   "labels": {"en": "Range", "de": "Reichweite"},                    "required": true,  "filterable": true,  "filterType": "range"},
    {"key": "battery_kwh",       "type": "number",  "unit": "kWh",  "labels": {"en": "Battery capacity", "de": "Batteriekapazität"},  "required": true,  "filterable": true,  "filterType": "range"},
    {"key": "charging_speed_kw", "type": "number",  "unit": "kW",   "labels": {"en": "Charging speed", "de": "Ladegeschwindigkeit"},  "required": false, "filterable": true,  "filterType": "range"},
    {"key": "drivetrain",        "type": "enum",                    "labels": {"en": "Drivetrain", "de": "Antrieb"},                  "required": true,  "filterable": true,  "filterType": "select", "enumValues": ["RWD", "FWD", "AWD"]},
    {"key": "seats",             "type": "number",                  "labels": {"en": "Seats", "de": "Sitzplätze"},                    "required": true,  "filterable": true,  "filterType": "range"},
    {"key": "autopilot",         "type": "boolean",                 "labels": {"en": "Driving assistant", "de": "Fahrassistent"},     "required": false, "filterable": true,  "filterType": "boolean"}
  ]'
),
(
  'cargo-bike',
  '{"en": "Cargo Bike", "de": "Lastenrad"}',
  '[
    {"key": "cargo_capacity_kg", "type": "number",  "unit": "kg",   "labels": {"en": "Cargo capacity", "de": "Zuladung"},             "required": true,  "filterable": true,  "filterType": "range"},
    {"key": "motor_assist",      "type": "boolean",                 "labels": {"en": "Motor assist", "de": "Motorunterstützung"},     "required": true,  "filterable": true,  "filterType": "boolean"},
    {"key": "battery_wh",        "type": "number",  "unit": "Wh",   "labels": {"en": "Battery capacity", "de": "Batteriekapazität"},  "required": false, "filterable": true,  "filterType": "range"},
    {"key": "frame_size",        "type": "enum",                    "labels": {"en": "Frame size", "de": "Rahmengröße"},              "required": true,  "filterable": true,  "filterType": "select", "enumValues": ["S", "M", "L"]},
    {"key": "wheel_count",       "type": "enum",                    "labels": {"en": "Wheels", "de": "Räder"},                        "required": true,  "filterable": true,  "filterType": "select", "enumValues": ["2", "3"]},
    {"key": "max_speed_kmh",     "type": "number",  "unit": "km/h", "labels": {"en": "Max assisted speed", "de": "Max. Geschwindigkeit"}, "required": false, "filterable": false}
  ]'
);
