# Fondoq Booking API — Automated Regression Suite

**Prepared by:** Nada Ayman Ramadan  
**Project:** Fondoq Booking API Contract Regression Suite (Postman + REST Assured)

---

## Repository Structure

```text
fondoq-api-tests/
├── postman/
│   ├── fondoq-booking.postman_collection.json
│   ├── public.postman_environment.json
│   ├── local.postman_environment.json
│   └── runner-results.json
├── restassured/
│   ├── pom.xml
│   └── src/test/java/com/fondoq/api/
│       ├── BookingBddContractTest.java
│       └── BookingNonBddAuthAndNegativeTest.java
├── docs/
│   ├── test_plan.md
│   └── bugs/
│       ├── BUG-001-invalid-booking-validation.md
│       └── BUG-002-delete-status-code-mismatch.md
└── README.md
```

---

## Running Postman Collection & Data-Driven Runner

1. Import `postman/fondoq-booking.postman_collection.json` and either `postman/public.postman_environment.json` or `postman/local.postman_environment.json` into Postman.
2. Select the environment (`baseUrl` is `https://restful-booker.herokuapp.com` for public or `http://localhost:3001` for local Docker).
3. Run the **Bookings CRUD & Lifecycle** folder in order (`01` through `07`); the collection pre-request script automatically fetches and stores `token` in collection variables, and each test creates and cleans up its own data.
4. For data-driven testing, open **Collection Runner**, select **Create Booking From CSV Data**, load `booking_test_data.csv`, run, and export results.

---

## Running REST Assured (`mvn test`)

From `fondoq-api-tests/restassured`:

```bash
# Run against default / public API
mvn test

# Run against local Docker instance
mvn test -DbaseUrl=http://localhost:3001
```

---

## BDD vs. Non-BDD Style: When to Use Which

- **BDD Style (`given()` / `when()` / `then()`):** Best for readable end-to-end user/business flows and inline response assertions (such as create -> get -> update -> patch -> delete lifecycle checks) where the sequence of setup, action, and expected outcome reads clearly like a specification.
- **Non-BDD Style (`RequestSpecification` & `Response`):** Best when you want to reuse or inspect a `RequestSpecification` object, capture a `Response` object explicitly for custom branching/logging, or structure focused setup/negative checks cleanly across reusable variables.
