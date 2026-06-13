---
name: add-api-test
description: Add new API test coverage to this Rest-Assured framework - a new endpoint, extra test cases, a POJO model, or a JSON schema. Use when the user asks to cover an endpoint or add tests.
---

# Add an API test

Goal: extend coverage while matching the framework's conventions exactly, then prove it compiles and runs.

## Steps

1. **Clarify the target** if not obvious: which endpoint/method, the request shape, and the expected responses (happy + negative + contract). Check the live API docs when relevant: https://restful-booker.herokuapp.com/apidoc/index.html

2. **Delegate the implementation** to the `api-test-generator` agent (it knows the conventions). Give it the endpoint details and ask for: client method(s), any model, the test class with happy/negative/schema cases, and a JSON schema if the response shape is new.

3. **Wire it up**:
   - New endpoint path -> `constants/ApiPaths.java`.
   - New test class -> register in `src/test/resources/testng.xml`.
   - New schema -> `src/test/resources/schemas/`.

4. **Verify**:
   ```bash
   mvn -o test-compile          # must compile
   mvn test -Dtest=<NewClass>   # run just the new tests
   ```

5. **Review** with the `api-test-reviewer` agent before declaring done, and fix anything it flags.

## Conventions (non-negotiable)
- Tests extend `BaseTest`, are independent and parallel-safe, and assert **status + body/schema**.
- HTTP goes through a `clients/` client; no inline `given()` in tests.
- Endpoints and status codes come from `constants/`; data from `TestDataFactory` or `testdata/`.
- Every `@Test` has `groups` and a `description`.
