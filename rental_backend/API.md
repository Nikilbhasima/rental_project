# Rental API (for oid_frontend)

Base: `http://localhost:8081` (Vite proxies `/api` and `/uploads` there).
Auth: `Authorization: Bearer <access_token>` from the existing OIDC flow.
Roles come from the token's `roles` claim (`OWNER`, `TENANT`, `SUPER_ADMIN`).
Ids are numbers, money is whole rupees. Errors use the existing `ApiError` shape
(`{success, httpCode, message, errors}`); 409 = conflict, 400 = validation, 404 = not found.

## Owner (`OWNER` / `SUPER_ADMIN`)

| Method | Path | Body / notes |
|---|---|---|
| POST | `/api/houses` | `{name, address}` → 201 House |
| GET | `/api/houses` | HouseSummary[] (flatCount, roomCount, rentedCount) |
| GET | `/api/houses/{id}` | House |
| POST | `/api/houses/{id}/flats` | `{name}` (alias `flatName`) → 201 Flat |
| GET | `/api/houses/{id}/flats` | FlatSummary[] |
| GET | `/api/flats/{id}` | Flat |
| GET | `/api/flats/options` | FlatOption[] (with houseName, for dropdowns) |
| GET | `/api/house/with-flats` | HouseWithFlats[] grouped for optgroup dropdowns: `{id, houseName, flats:[{id, flatName}]}`; houses sorted by id, flats by id, houses without flats omitted (actual route is singular `/api/house`, unlike the plural paths above) |
| POST | `/api/room` | multipart: `flatId`, `roomName`/`name`, `roomPrice`/`monthlyRent`, `description`, `files`/`photos` → 201 Room (actual route is singular `/api/room`, unlike the plural paths above) |
| GET | `/api/room/flat/{flatId}` | Room[] (with current tenant when rented) |
| GET | `/api/room` | RoomOverview[] (all rooms + house/flat names) |
| GET | `/api/room/{id}` | Room |
| PUT | `/api/room/{id}/price` | `{amount}` → 204 (records PriceChange; unpaid current month follows) |
| POST | `/api/room/prices` | `{roomIds[], amount}` → `{changed, unchanged}` (all-or-nothing) |
| GET | `/api/room/{id}/price-history` | PriceChange[] newest first |
| GET | `/api/room/{id}/tenancies` | Tenancy[] newest first |
| GET | `/api/room/{id}/payment-history` | RoomPaymentRow[] all tenants, newest month first |
| POST | `/api/tenants` | multipart: `phone`, `email`, `username`/`fullName`, `image` → 201 `{tenant, defaultPassword}` (password returned once) |
| GET | `/api/tenants` | TenantListItem[] (with current rooms) |
| GET | `/api/tenants/{id}` | TenantAccount |
| PATCH | `/api/tenants/{id}/active` | `{active}` → 204 |
| POST | `/api/tenants/{id}/assign-rooms` | `{startDate, items:[{roomId, advancePaid}]}` → `{assigned}`; vacant rooms only, one house only, all-or-nothing |
| PATCH | `/api/tenants/tenancies/{tenancyId}/end` | `{endDate?}` → Tenancy (room becomes vacant) |
| GET | `/api/tenancies/{id}/payments` | Payment[] newest first (creates missing rent rows at the price in effect that month) |
| POST | `/api/tenancies/{id}/rent-payments` | `{month:"2026-11", amount}` → 204 (partial payments allowed; overpay → 409) |
| POST | `/api/tenancies/{id}/bills` | `{month, type:"electricity"\|"water", amount, paid}` → 204 |
| PATCH | `/api/payments/{id}/bills/{type}` | `{amount?, paid?}` → Payment |
| GET | `/api/complaints` | ComplaintView[] (owner: all, unresolved first) |
| PATCH | `/api/complaints/{id}/status` | `{status, note}` → 204 |
| GET | `/api/owner/notifications` | OwnerNotification[] (pending complaints, then overdue rent) |
| POST | `/user/register` | legacy multipart used by AddTenantForm → 201 `{tenant, defaultPassword}` |

## Tenant (`TENANT`) — identity is always taken from the token

| Method | Path | Notes |
|---|---|---|
| GET | `/api/me` | `{id, tenantId(publicId), username, email, fullName, role, mustChangePassword}` |
| GET | `/api/me/rooms` | MyRoom[] (current rooms only) |
| GET | `/api/me/payments?tenancyId=` | Payment[] for own tenancy |
| GET | `/api/me/price-history?tenancyId=` | PriceChange[] from move-in only |
| GET | `/api/me/reminders` | RentReminder[] (due day = `app.rental.rent-due-day`, default 5) |
| GET | `/api/me/profile` | TenantAccount |
| PUT | `/api/me/profile` | multipart: fullName, dateOfBirth, address, occupation, emergencyName, emergencyPhone, citizenshipNumber, newCitizenshipCard |
| POST | `/api/me/change-password` | `{currentPassword, newPassword}` (≥8 chars, clears mustChangePassword) |
| GET/POST/PUT/DELETE | `/api/me/members[/{id}]` | max 15, no duplicate name+type per tenant |
| GET/POST | `/api/complaints` | tenant: own complaints; POST `{tenancyId, category, title, description}` |

Tenant login: phone, email, or username + the generated password (first login forces a change).
Photos/cards are stored under `app.upload-dir` (default `./uploads`, created at startup) and served at `/uploads/...`.
Room photos (`POST /api/room` field `files`, aliases `photos`): JPG/PNG/WebP only, ≤5 MB each
(multipart cap 10 MB/file), extension must match the MIME type; the first photo is the cover.
Invalid type/size → 409 with an `ApiError` message, and any photos already saved for that
request are deleted. Stored `photos` values are paths like `/uploads/rooms/<ts>_<id>.jpg` —
prefix them with the backend origin (`http://localhost:8081`) when displaying.

## Frontend client

`oid_frontend/src/api/api.ts` exposes typed functions for every endpoint above
(`getHouses`, `addRoom`, `createTenant`, `assignRooms`, `getPayments`, `getMyRooms`, …)
and `src/api/types.ts` mirrors these DTOs.
