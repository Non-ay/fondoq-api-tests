# Bug report

- **ID:** BUG-002
- **Title:** DELETE /booking/{id} returns 201 Created instead of 204 No Content
- **Endpoint:** DELETE /booking/{id}
- **Severity / Priority:** Medium / P2
- **Environment:** Public (`https://restful-booker.herokuapp.com`)

## Steps to reproduce
1. Authenticate via `POST /auth` to obtain a valid token.
2. Create a booking via `POST /booking` and note its `bookingid`.
3. Send `DELETE /booking/{id}` with header `Cookie: token=<token>`.

## Expected result (quote the contract)
Per `api_contract.md`: `DELETE /booking/{id}` expected success is `204 No Content`.

## Actual result (status, body, timing)
The partner API responds with HTTP `201 Created` (`Created` body) instead of `204 No Content` (< 2000ms).

## Evidence
- Observed during chained CRUD execution in Postman (`05 DELETE Booking`) and REST Assured (`BookingBddContractTest.createGetUpdatePatchDeleteLifecycleBdd`).
