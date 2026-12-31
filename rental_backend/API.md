# Rental API (for oid_frontend)

Base: `http://localhost:8081` (Vite proxies `/api` and `/uploads` there).
Auth: `Authorization: Bearer <access_token>` from the existing OIDC flow.
Roles come from the token's `roles` claim (`OWNER`, `TENANT`, `SUPER_ADMIN`).
Ids are numbers, money is whole rupees. Errors use the existing `ApiError` shape
(`{success, httpCode, message, errors}`); 409 = conflict, 400 = validation, 404 = not found.
Endpoints annotated with `@MessageParameter` wrap their payload in the envelope
`{message, data}` (see `MyResponseInterceptor`); frontend API functions unwrap `.data`.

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
| POST | `/api/room` | multipart: `flatId`, `roomName`/`name`, `roomPrice`/`monthlyRent`, `description`, `files`/`photos` → 201 `{message, data: Room}` (actual route is singular `/api/room`, unlike the plural paths above) |
| GET | `/api/room/flat/{flatId}` | Room[] (with current tenant when rented) |
| GET | `/api/house/{houseId}/flats-with-rooms` | FlatWithRooms[] — this house's flats, each with its rooms nested (`{id, houseId, name, rooms: Room[]}`; vacant rooms have `tenant: null`, flats without rooms get `rooms: []`). Read via MyBatis (`HouseStructureMapper`), 404 when the house is not visible to the caller |
| GET | `/api/room` | RoomOverview[] (all rooms + house/flat names) |
| GET | `/api/room/{id}` | Room |
| PUT | `/api/room/{id}/price` | `{amount}` → 204 (records PriceChange; unpaid current month follows) |
| POST | `/api/room/prices` | `{roomIds[], amount}` → `{changed, unchanged}` (all-or-nothing) |
| GET | `/api/room/{id}/price-history` | PriceChange[] ascending by id |
| GET | `/api/room/{id}/tenancies` | Tenancy[] newest first |
| GET | `/api/room/{id}/payment-history` | RoomPaymentRow[] all tenants, newest month first |
| POST | `/api/tenants` | multipart/form-data: `phone`, `email`, `username`/`fullName`, citizenship photo as `image` (aliases `citizenshipCard`, `file`) → 201 `{message, data: {tenant, defaultPassword}}`; every tenant starts with the default password `"password"` (returned once; tenant must change it at first login) |
| GET | `/api/tenants` | TenantListItem[] (with current rooms) |
| GET | `/api/tenants/{id}` | TenantAccount |
| PATCH | `/api/tenants/{id}/active` | `{active}` → 204 |
| POST | `/api/tenants/{id}/assign-rooms` | `{startDate, items:[{roomId, advancePaid}]}` → `{assigned}`; vacant rooms only, one house only, all-or-nothing |
| PATCH | `/api/tenants/tenancies/{tenancyId}/end` | `{endDate?}` → Tenancy (room becomes vacant) |
| GET | `/api/tenancies/{id}/payments` | Payment[] newest first (creates missing rent rows at the price in effect that month) |
| GET | `/api/tenancies/{id}/payment-summary` | PaymentSummary for the room modal's "Current Payment" tab: `{tenancyId, roomId, roomName, roomStatus, tenantId, tenantName, startDate, endDate, advancePaid, rent/electricity/water/total: {totalBilled, paid, pending}, monthlyRent: [{id, month, rentDue, paid, pending, status:"paid"\|"partly_paid"\|"unpaid"}], payments: Payment[], paymentLog: [{id, date, type:"advance_received"\|"advance_applied"\|"rent_payment"\|"bill_added"\|"bill_updated"\|"bill_payment"\|"bill_paid"\|"bill_unpaid", amount, month, billType, paymentId}]}` — totals are since move-in, months newest first; rent rows are created at the start of their month (move-in month pro-rated per day when mid-month) with the advance applied oldest-first; future months the advance covers are also created now (e.g. Rs 3,000 advance at Rs 1,000/month shows Jan–Mar paid), uncovered future months are created when their month arrives; every advance receipt/application, rent payment (incl. partials) and bill event is kept in `paymentLog` (newest first) |
| GET | `/api/room/{id}/current-payment-summary` | Same PaymentSummary for the room's current tenant (404 when vacant); no need to fetch tenancies first |
| POST | `/api/tenancies/{id}/rent-payments` | `{month:"2026-11", amount}` → 204 (one month's partial/full payment; logged; overpay → 409) |
| POST | `/api/tenancies/{id}/rent-payments/bulk` | `{amount}` → 204 (one payment across months: smallest pending month first, then next — e.g. Nov & Dec Rs 1,500 each paid Rs 2,000 → Nov paid, Dec Rs 500 paid / Rs 1,000 due; each month's slice logged) |
| POST | `/api/tenancies/{id}/utility-payments` | `{amount}` → 204 (one payment across unpaid utility bills: smallest pending bill first — e.g. water Rs 200 + electricity Rs 300 paid Rs 400 → water paid, electricity Rs 100 paid / Rs 200 due) |
| POST | `/api/tenancies/{id}/advance-payments` | `{amount, date?}` → 204 (advance received after move-in; logged as received, then applied oldest-first incl. creating covered future months) |
| POST | `/api/tenancies/{id}/bills` | `{month, type:"electricity"\|"water", amount, paid}` → 204 (only for months that have ended — a month's utility amount is known at its end; earlier → 409) |
| PATCH | `/api/payments/{id}/bills/{type}` | `{amount?, paid?, paidAmount?}` → Payment (`paidAmount` = amount paid now (added to already-paid amount, capped at bill total); `paid` reflects full payment; partial payments logged as `bill_payment`) |
| GET | `/api/complaints` | ComplaintView[] (owner: all, unresolved first) |
| PATCH | `/api/complaints/{id}/status` | `{status, note}` → 204 |
| GET | `/api/owner/notifications` | OwnerNotification[] (pending complaints, then overdue rent) |
| POST | `/user/register` | legacy multipart (plain fields `phone`, `email`, `username`, `image`) used by AddTenantForm → 201 `{message, data: {tenant, defaultPassword}}` (`"password"`) |
| POST | `/user/register-client` | multipart shape sent by `oid_frontend`'s `registerTenant()` (`src/features/tenants/tenantApi.ts`, called via TanStack Query `useRegisterTenant`): one form with plain fields `phone`, `username`, `email`, `image` (citizenship photo; aliases `citizenshipCard`, `file`) → 201 `{message, data: {tenant, defaultPassword}}` (`"password"`) |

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

Tenant login: phone, email, or username + the default password `"password"` (first login forces a change via `POST /api/me/change-password`).
Photos/cards are stored under `app.upload-dir` (default `./uploads`, created at startup) and served at `/uploads/...`.
Room photos (`POST /api/room` field `files`, aliases `photos`): JPG/PNG/WebP only, ≤5 MB each
(multipart cap 10 MB/file), extension must match the MIME type; the first photo is the cover.
Invalid type/size → 409 with an `ApiError` message, and any photos already saved for that
request are deleted. `photos` in responses are absolute URLs
(`http://localhost:8081/uploads/rooms/<ts>_<id>.jpg`, via `app.base-url`) — usable directly as `<img src>`.

## Frontend client

`oid_frontend/src/api/api.ts` exposes typed functions for every endpoint above
(`getHouses`, `addRoom`, `createTenant`, `assignRooms`, `getPayments`, `getMyRooms`, …)
and `src/api/types.ts` mirrors these DTOs.
