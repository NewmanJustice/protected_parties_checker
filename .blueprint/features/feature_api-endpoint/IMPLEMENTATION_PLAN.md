# Implementation Plan: Java API Migration

## Summary

Migrate the Protected Parties Checker API from JavaScript to Java as specified in SYSTEM_SPEC.md. The implementation will use Spring Boot for the REST API with the existing `src/main/java/app/` package structure. JavaScript artifacts will be removed after Java implementation is complete.

## Files to Create/Modify

| Path | Action | Purpose |
|------|--------|---------|
| `build.gradle` | Create | Gradle build with Spring Boot, Jackson, JUnit 5 |
| `settings.gradle` | Create | Project settings |
| `src/main/java/app/Application.java` | Create | Spring Boot entry point |
| `src/main/java/app/api/ProtectedPartiesController.java` | Create | REST endpoint `/api/protected-parties/match` |
| `src/main/java/app/model/AddressTokens.java` | Create | Parsed address components (postcode, numbers, text) |
| `src/main/java/app/model/MatchRequest.java` | Create | Request DTO with address field |
| `src/main/java/app/model/MatchResponse.java` | Create | Response DTO with score and explain |
| `src/main/java/app/model/Explanation.java` | Create | Explainability output structure |
| `src/main/java/app/model/ProtectedAddress.java` | Create | Protected address with normalized/tokenized forms |
| `src/main/java/app/service/AddressNormalizer.java` | Create | Normalize and tokenize addresses |
| `src/main/java/app/service/ScoringEngine.java` | Create | Weighted Jaccard scoring with capping |
| `src/main/java/app/service/ProtectedAddressIndex.java` | Create | Load JSON data, build IDF weights |
| `src/main/java/app/security/AuthenticationFilter.java` | Create | Bearer token validation, role checking |
| `src/main/java/app/audit/AuditLogger.java` | Create | Immutable audit log entries |
| `src/main/resources/application.properties` | Create | Spring configuration |
| `src/test/java/app/ApiEndpointTest.java` | Create | JUnit 5 tests matching existing acceptance criteria |
| `src/app/` | Delete | Remove JavaScript implementation |
| `src/app.js` | Delete | Remove JavaScript entry point |
| `test/` | Delete | Remove JavaScript tests |
| `package.json` | Delete | Remove Node.js config |
| `package-lock.json` | Delete | Remove Node.js lockfile |
| `node_modules/` | Delete | Remove Node.js dependencies |

## Implementation Steps

1. **Create Gradle build files** - Set up `build.gradle` with Spring Boot 3.x, Jackson for JSON, JUnit 5 for testing

2. **Create model classes** - `AddressTokens`, `MatchRequest`, `MatchResponse`, `Explanation`, `ProtectedAddress` in `app.model`

3. **Implement AddressNormalizer** - Port normalization logic: uppercase, remove punctuation, expand abbreviations (ST→STREET), tokenize postcode/numbers/text

4. **Implement ProtectedAddressIndex** - Load JSON files from `src/main/resources/`, normalize all addresses at startup, compute IDF weights

5. **Implement ScoringEngine** - Port weighted scoring: postcode (40%), numbers (20%), text Jaccard (40%), apply caps (postcode mismatch→50, number mismatch→80)

6. **Implement AuthenticationFilter** - Bearer token extraction, role mapping, permitted roles check

7. **Implement AuditLogger** - Log detection actions with timestamp, user, address, score, immutable flag

8. **Create ProtectedPartiesController** - `POST /api/protected-parties/match` endpoint wiring all components

9. **Create Application entry point** - Spring Boot main class with component scanning

10. **Write JUnit tests** - Port all 20 acceptance criteria tests from JavaScript to JUnit 5 with Spring MockMvc

11. **Remove JavaScript artifacts** - Delete `src/app/`, `src/app.js`, `test/`, `package.json`, `package-lock.json`, `node_modules/`

## Risks/Questions

- **Gradle wrapper**: Should generate `gradlew` for CI reproducibility
- **Java version**: Recommend Java 17+ for Spring Boot 3.x compatibility
- **Test data**: Keep `data/` directory or only use `src/main/resources/` copies?
- **orchestr8 dependency**: The `package.json` includes orchestr8 for agent workflow - may need alternative approach for Java project or keep minimal `package.json` for that purpose only
