# WEBDEV2 Week 16 Defects and Retests

## DEF-16-01 — Spring Security compile-time handler placement

- **Symptom:** Maven compiler reported `cannot find symbol: method accessDeniedHandler(...)` on `CsrfConfigurer` in `SecurityConfig.java`.
- **Root cause:** The access-denied handler was attached to the CSRF configurer, where the installed Spring Security API does not expose that method.
- **Fix:** Keep CSRF repository and request handler under `.csrf(...)`; configure the handler under `.exceptionHandling(...)` with the authentication entry point.
- **Changed file:** `src/main/java/com/example/webdev2/security/SecurityConfig.java`.
- **Retest:** `mvnw.cmd test`; attach actual result. Status: PENDING.

## DEF-16-02 — Reader logout matched Manager-only POST rule

- **Symptom/risk:** A READER could authenticate and read, but `POST /api/auth/logout` also matched the general `POST /api/**` Manager-only rule.
- **Root cause:** Endpoint-specific logout authorization was missing before the broad POST matcher.
- **Fix:** Add `requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()` before the Manager-only POST rule. CSRF remains required.
- **Changed file:** `SecurityConfig.java`.
- **Retest:** `SecurityApiTest.readerCanLogoutAndSessionIsInvalidated` and browser UAT-07. Status: PENDING.

## DEF-16-03 — DB_PASSWORD process configuration

- **Symptom:** A prior startup log reported `using password: NO`; a later log reported `using password: YES` but still received 1045.
- **Root cause:** The process first received an empty DB_PASSWORD; the later 1045 means the supplied value still did not match the account/password/host selected by MySQL.
- **Fix/diagnosis:** Set the three DB environment variables in the same PowerShell process, verify the same credential by a separate CLI login, and check `CURRENT_USER()`. Do not solve it by granting more privileges or using root.
- **Retest:** Record successful application startup using the restricted runtime account. Status: PENDING.
