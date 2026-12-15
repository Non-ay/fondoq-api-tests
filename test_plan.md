# Test plan - Fondoq Booking API

**Author:** Nada Ayman Ramadan  
**Target API:** Fondoq Booking API (v1)

## Scope
- **In Scope:** All contract endpoints (`GET /ping`, `GET /booking`, `GET /booking/{id}`, `POST /booking`, `PUT /booking/{id}`, `PATCH /booking/{id}`, `DELETE /booking/{id}`), authentication (`POST /auth`), response time (< 2s), Content-Type headers, field/type validation, negative/unauthorized cases, and data-driven creation (`booking_test_data.csv`).
- **Out of Scope:** UI/mobile rendering, payment gateway settlement outside the booking API contract, and performance/load testing beyond single-request SLA (< 2000ms).

## Approach
- **Manual Exploratory:** Manual inspection of all endpoints against `api_contract.md` to establish baseline payloads and spot discrepancies.
- **Postman Automation:** Collection organized by endpoint group with a collection pre-request script acquiring `token`, chained CRUD + 404 lifecycle tests, negative auth checks, and Collection Runner execution against `booking_test_data.csv`.
- **REST Assured Automation:** Maven suite (`mvn test`) with JUnit 5 covering BDD (`given()/when()/then()`) lifecycle and validation tests plus Non-BDD (`RequestSpecification` and `Response`) authentication and negative tests.

## Environments
- **Public Test Environment:** `https://restful-booker.herokuapp.com` (`public.postman_environment.json` or `-DbaseUrl=https://restful-booker.herokuapp.com`).
- **Local Docker Environment:** `http://localhost:3001` via `docker run -d -p 3001:3001 mwinteringham/restfulbooker` (`local.postman_environment.json` or `-DbaseUrl=http://localhost:3001`).
- Variables (`baseUrl`, `token`, `bookingId`) are parameterized—never hard-coded in requests.

## Test cases
| ID | Endpoint | Scenario | Expected | Automated in |
|---|---|---|---|---|
| TC-01 | GET /ping | Service healthcheck | 200, < 2000ms | Postman |
| TC-02 | POST /auth | Valid admin login | 200 with non-empty `token` | Postman pre-request & REST Assured Non-BDD |
| TC-03 | POST /booking | Create valid booking with all fields | 200 with `bookingid` and `booking` object | Postman & REST Assured BDD |
| TC-04 | GET /booking/{id} | Retrieve created booking with `Accept: application/json` | 200 matching booking payload | Postman & REST Assured BDD |
| TC-05 | PUT /booking/{id} | Full update with valid auth token | 200 with updated booking fields | Postman & REST Assured BDD |
| TC-06 | PATCH /booking/{id} | Partial update (`additionalneeds`) with auth | 200 with patched field | Postman & REST Assured BDD |
| TC-07 | DELETE /booking/{id} | Delete created booking with auth | 204 (or contract delete status), < 2000ms | Postman & REST Assured BDD |
| TC-08 | GET /booking/{id} | Fetch deleted or unknown booking ID | 404 Not Found | Postman & REST Assured BDD |
| TC-09 | GET /booking | Filter bookings by query params (`firstname`, `lastname`) | 200 with matching booking IDs | Postman |
| TC-10 | DELETE /booking/{id} | Delete without credentials | 403 Forbidden | Postman & REST Assured Non-BDD |
| TC-11 | PUT /booking/{id} | Update without credentials | 403 Forbidden | Postman |
| TC-12 | POST /booking | Missing `firstname` (`booking_test_data.csv` TC08) | 400 Bad Request | Postman Runner |
| TC-13 | POST /booking | `totalprice` <= 0 (`booking_test_data.csv` TC10/TC11) | 400 Bad Request | Postman Runner & REST Assured Non-BDD |
| TC-14 | POST /booking | `checkout` before `checkin` (`booking_test_data.csv` TC12) | 400 Bad Request | Postman Runner & REST Assured BDD |
| TC-15 | POST /booking | Invalid date or non-boolean `depositpaid` (TC14/TC15) | 400 Bad Request | Postman Runner |

## Entry and exit criteria
- **Entry:** Contract (`api_contract.md`), test data (`booking_test_data.csv`), and reachable target environment (`baseUrl`).
- **Exit:** Full Postman collection + CSV runner executed, `mvn test` run completed, and all contract mismatches logged as bug reports.

## Risks
- Shared public test server state or rate/reset behavior could cause flaky data if tests do not create and clean up their own test records.
- Partner API implementation differences from `api_contract.md` (such as error status codes or `201` vs `204` on delete) may fail strict contract assertions.
