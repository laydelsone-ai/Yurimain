# Adenium Coofe 2.1.0 — Premium Commerce

## Visual redesign
- Rebuilt the authenticated application shell with an elevated brand header, explicit connection state, role-aware navigation, and a warm premium surface system.
- Reorganized the administrator home into a revenue-led operations dashboard with period controls, average ticket, finance KPIs, product ranking, worker performance, low-stock attention, and recent activity.
- Reworked product cards to give photography, category, selling price, stock condition, and the primary action a clearer hierarchy.
- Kept the worker entry focused on opening the POS quickly.

## Preserved behavior
- Existing owner, worker, customer, and local-station roles and navigation targets.
- Room local persistence and pending-operation queues.
- Offline sale recording and the existing synchronization worker.
- QR transfer / local station flows.
- Product unit, subunit, and equivalence calculations.
- Inventory adjustments, physical counts, sale history, and server-confirmed dashboard data.

## Reliability
- No Supabase schema changes or business-data writes were made for this release.
- Backend keep-alive now runs every five minutes and validates the Render endpoint plus read-only Supabase PostgreSQL health/catalog/announcement queries.
- An unauthenticated inventory-adjustment smoke test continues to assert HTTP 401, protecting stock from heartbeat writes.

## Build
- Android version: 2.1.0 (versionCode 23).
- GitHub Actions runs unit tests and builds the debug APK.
- A signed production APK is produced only when the permanent release keystore secrets are configured.
