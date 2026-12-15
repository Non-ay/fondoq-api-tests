# Bug report

- **ID:** BUG-001
- **Title:** Invalid booking payloads (missing required fields, non-positive totalprice, invalid dates) are not rejected with 400
- **Endpoint:** POST /booking
- **Severity / Priority:** High / P1
- **Environment:** Public (`https://restful-booker.herokuapp.com`)

## Steps to reproduce
1. Send a `POST /booking` request with `Content-Type: application/json` using invalid payloads from `booking_test_data.csv` (for example, `totalprice: 0`, `totalprice: -150`, `checkout` earlier than `checkin`, or invalid date `2026-13-01`).
2. Observe the HTTP status code and response body.

## Expected result (quote the contract)
Per `api_contract.md`: `POST /booking` expected on invalid input is `400 when a rule above is broken` (`totalprice` integer greater than 0, `bookingdates.checkin` and `checkout` valid `YYYY-MM-DD` with `checkout` after `checkin`).

## Actual result (status, body, timing)
The endpoint returns `200 OK` (or `500 Internal Server Error` on malformed dates) instead of `400 Bad Request`, creating invalid bookings or returning server errors (< 2000ms).

## Evidence
- Verified via Postman Collection Runner (`booking_test_data.csv` rows TC08–TC15) and REST Assured negative tests (`BookingBddContractTest`, `BookingNonBddAuthAndNegativeTest`).
