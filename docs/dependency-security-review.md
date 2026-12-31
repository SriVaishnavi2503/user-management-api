# Dependency Security Review

## Scope and Evidence

This review analyzes the generated OWASP Dependency-Check reports:

- `target/dependency-check/dependency-check-report.html`
- `target/dependency-check/dependency-check-report.json`

The report identifies 9 vulnerable dependency entries and 102 unique CVE identifiers. Several entries are CPE/package duplicates: `spring-core` and `spring-web` have the same Spring Framework CVE set, while `spring-boot-starter-data-jpa` and `spring-data-jpa` overlap on `CVE-2026-47834`.

The NVD-derived dependency findings are report evidence, not proof that every identified attack is reachable in this application. The Sonatype OSS Index supplemental analyzer also reported HTTP 401 errors, so its additional findings could not complete.

## Dependency Inventory

### 1. Angus Activation 2.0.2

- **Classification:** Transitive dependency of JAXB/Hibernate runtime.
- **CVE count:** 1.
- **CVEs:**
  - CVE-2025-7962 — Medium — CVSS 7.5.
- **Fixed version:** 2.0.4, according to the report's vulnerable-software range.
- **Recommended upgrade:** Angus Activation 2.0.4 or newer in the 2.0.x line.
- **Java 17 / Spring Boot 3.2 compatibility:** Java 17-compatible. Prefer an upgrade managed through a later Spring Boot 3.x BOM rather than a standalone pin.
- **Application relevance:** Low to medium. The application does not use Jakarta Mail or SMTP functionality. The finding is dependency evidence that may be dormant unless mail-related classes are reachable.
- **Confirmation:** Potential/indirect match. The NVD finding is relevant to a package/CPE match, but the SMTP route is outside the application scope.

### 2. Hibernate Validator 8.0.1.Final

- **Classification:** Transitive dependency of `spring-boot-starter-validation`.
- **CVE count:** 1.
- **CVEs:**
  - CVE-2025-15104 — Medium — CVSS 5.3.
- **Fixed version:** The report does not establish a precise fixed dependency version. Its affected-range output is not sufficient to determine a safe patch level.
- **Recommended upgrade:** Upgrade through a later Spring Boot 3.x BOM, then rescan. The preferred target is a maintained Hibernate Validator 8.x release compatible with Spring Boot 3.5.x, rather than a standalone guess.
- **Java 17 / Spring Boot 3.2 compatibility:** Hibernate Validator 8.x is Jakarta Validation compatible and Java 17-compatible. A future Boot upgrade must be tested because validation internals and constraint annotations could change.
- **Application relevance:** Medium. This application uses Jakarta Bean Validation for create and PATCH requests, so the dependency is reachable, although the report alone does not prove an exploitable condition for this API.
- **Confirmation:** Confirmed dependency presence; exploitability for CVE-2025-15104 remains unconfirmed by application-level evidence.

### 3. Jackson Databind 2.15.4

- **Classification:** Transitive dependency of `spring-boot-starter-json` and Spring Boot 3.2.12.
- **CVE count:** 5.
- **CVEs and scores:**
  - CVE-2026-54512 — High — CVSS 8.1.
  - CVE-2026-54513 — High — CVSS 8.1.
  - CVE-2026-54514 — Medium — CVSS 5.3.
  - CVE-2026-54515 — Medium — CVSS 5.3.
  - CVE-2023-35116 — Medium — CVSS 4.7.
- **Fixed version:** Report ranges indicate versions up to 2.18.8, selected 2.19/2.21 lines, and 3.1.4 are affected by different findings. Safe release bands include 2.18.9+ and 2.21.5+; 2.21.5 is an available compatible 2.x-style upgrade target subject to Spring Boot alignment.
- **Recommended upgrade:** Prefer Spring Boot 3.5.16 or a maintained 3.5.x release, which should supply a Spring-aligned patched Jackson line. If managed upgrades are not sufficient, pin a verified patched Jackson 2.x version rather than crossing to Jackson 3.
- **Java 17 / Spring Boot 3.2 compatibility:** Jackson 2.18/2.21 lines are Java 17-compatible. Major Jackson 3 upgrades require a compatibility migration and are not recommended for this change.
- **Application relevance:** High. Jackson processes request JSON for REST DTOs and serializes response DTOs, so the dependency is directly in the request/response path.
- **Confirmation:** Confirmed dependency presence and active use. Exploitability depends on the specific gadget/data-binding feature; no code evidence proves an exploit path, but this is a higher-priority finding.

### 4. Apache Log4j API 2.21.1

- **Classification:** Transitive dependency from Spring Boot starter logging through `log4j-to-slf4j`.
- **CVE count:** 7.
- **CVEs and scores:**
  - CVE-2026-34477 — Medium — CVSS 5.9.
  - CVE-2026-34478 — Medium — CVSS 7.5.
  - CVE-2026-34479 — Medium — CVSS 7.5.
  - CVE-2026-34480 — Medium — CVSS 7.5.
  - CVE-2026-34481 — Medium — CVSS 7.5.
  - CVE-2025-68161 — Medium — CVSS 4.8.
  - CVE-2026-49844 — Medium — CVSS 5.9.
- **Fixed version:** Report ranges identify Log4j API/Log4j2 fixes through 2.25.5 and 2.26.1 for specific findings.
- **Recommended upgrade:** 2.25.5 or 2.26.1 in the Log4j 2.x line, preferably managed by Spring Boot. Do not add Log4j Core unless it is intentionally needed; this application uses SLF4J logging through Logback.
- **Java 17 / Spring Boot 3.2 compatibility:** Patched 2.25.x and 2.26.x releases support modern Java, but the dependency remains a Spring-managed transitive component. A later Spring Boot BOM is safer than isolated version pinning.
- **Application relevance:** Low to medium. The API package is present, but no JsonTemplateLayout or attacker-controlled MapMessage patterns are evident. The reported CVEs may not be reachable in normal REST request handling.
- **Confirmation:** Confirmed package presence; many findings are condition-specific and not confirmed reachable.

### 5. Spring Boot Starter Data JPA 3.2.12

- **Classification:** Direct dependency declared in `pom.xml` through `spring-boot-starter-data-jpa`.
- **CVE count:** 1.
- **CVEs:**
  - CVE-2026-47834 — Medium — CVSS 6.5.
- **Fixed version:** The report identifies fixed Spring Data JPA bands at 3.4.16+, 3.5.14+, 4.0.6.1+, or 4.1.0.1+ for the underlying CVE.
- **Recommended upgrade:** Upgrade the Spring Boot parent to a maintained 3.5.x release, such as 3.5.16, rather than overriding only the starter artifact. This should align Spring Data JPA and Spring Framework versions.
- **Java 17 / Spring Boot 3.2 compatibility:** Spring Boot 3.5.x supports Java 17 and is a smaller framework migration than Boot 4.x.
- **Application relevance:** Medium. JPA is directly used for user persistence and repository operations. The CVE concern depends on crafted Sort/property paths; this API has no exposed sort-path parameters, but Spring Data internals remain in use.
- **Confirmation:** Potential false-positive/duplicate attribution. The vulnerable implementation is more likely Spring Data JPA; the Spring Boot starter itself is a packaging artifact. The underlying CVE should be assessed against `spring-data-jpa`.

### 6. Spring Core 6.1.15

- **Classification:** Transitive dependency from `spring-boot-starter-web` and JPA starters.
- **CVE count:** 34.
- **CVEs and scores:**

**Critical — 6**

- CVE-2026-41855 — 9.8.
- CVE-2026-47884 — 9.8.
- CVE-2026-47891 — 9.8.
- CVE-2026-47892 — 9.8.
- CVE-2026-59313 — 9.8.
- CVE-2026-59283 — 9.1.

**High — 10**

- CVE-2026-41838 — 7.5.
- CVE-2026-41842 — 7.5.
- CVE-2026-41848 — 7.5.
- CVE-2026-41850 — 7.5.
- CVE-2026-41851 — 7.5.
- CVE-2026-47885 — 7.5.
- CVE-2026-47886 — 7.5.
- CVE-2026-47888 — 7.5.
- CVE-2026-47893 — 7.5.
- CVE-2026-59282 — 7.5.

**Medium — 15**

- CVE-2026-22740 — 6.5.
- CVE-2026-41844 — 6.1.
- CVE-2026-41845 — 6.1.
- CVE-2026-41846 — 6.1.
- CVE-2026-47887 — 6.1.
- CVE-2026-59281 — 6.1.
- CVE-2026-22737 — 5.9.
- CVE-2026-41840 — 5.9.
- CVE-2026-41841 — 5.9.
- CVE-2026-41843 — 5.9.
- CVE-2026-22745 — 5.3.
- CVE-2026-41852 — 5.3.
- CVE-2026-41853 — 5.3.
- CVE-2026-59280 — 4.3.
- CVE-2026-41839 — 4.2.

**Low — 3**

- CVE-2026-59314 — 3.7.
- CVE-2026-22741 — 3.1.
- CVE-2026-22735 — 2.6.

- **Fixed version:** For the 6.1.x line, report ranges indicate fixes at 6.1.26–6.1.29, depending on the CVE. A safe 6.1 target is 6.1.29 or later.
- **Recommended upgrade:** Spring Boot 3.5.16 or a maintained 3.5.x release, using the BOM-managed Spring Framework 6.2 line. This is preferable to overriding `spring-core` alone.
- **Java 17 / Spring Boot 3.2 compatibility:** Spring Framework 6.2 and Spring Boot 3.5 support Java 17.
- **Application relevance:** Mixed. The application uses Spring MVC, core, Jackson, JPA, validation, embedded Tomcat, and REST request handling. Features such as WebFlux, RSocket, XsltView, JMS gadget conversion, WebSocket session handling, or SpEL input are not present and reduce relevance for several findings. MVC deserialization, static resource handling, and multipart behavior can remain relevant.
- **Confirmation:** Confirmed dependency presence. Individual exploitability is not established; several CVEs are condition-specific and may be false positives or reduced-relevance matches for this application.

### 7. Spring Data JPA 3.2.12

- **Classification:** Transitive dependency of `spring-boot-starter-data-jpa`.
- **CVE count:** 1.
- **CVEs:**
  - CVE-2026-47834 — Medium — CVSS 6.5.
- **Fixed version:** 3.4.16+, 3.5.14+, or corresponding maintained newer lines.
- **Recommended upgrade:** Spring Boot 3.5.16 or another maintained 3.5.x release, which should align Spring Data JPA with a patched version.
- **Java 17 / Spring Boot 3.2 compatibility:** Java 17-compatible and supported in Spring Boot 3.5.
- **Application relevance:** Medium. The project has repositories with derived finders and no exposed Sort API. Crafted Sort/property paths are not accepted by the current endpoints.
- **Confirmation:** Potentially relevant package match, but application reachability is limited.

### 8. Spring Web 6.1.15

- **Classification:** Transitive dependency of `spring-boot-starter-web`.
- **CVE count:** 34.
- **CVEs and scores:** The same 34 CVE set and scores as Spring Core above.
- **Fixed version:** Use Spring Framework 6.1.29+ or preferably the 6.2.x line managed by Spring Boot 3.5.16.
- **Recommended upgrade:** Upgrade the Spring Boot parent to a maintained 3.5.x release after compatibility testing.
- **Java 17 / Spring Boot 3.2 compatibility:** Compatible for Java 17 and Spring Boot 3.5.
- **Application relevance:** High for the MVC framework because HTTP requests, DTO binding, multipart handling, exception handling, and static resources are directly used. Many listed WebFlux/RSocket/JMS/SpEL findings are not expected to be reachable.
- **Confirmation:** Confirmed dependency presence. Confirmed use of MVC, JSON, and request parsing. Individual exploits require application-specific conditions.

### 9. Tomcat Embedded Core 10.1.33

- **Classification:** Transitive dependency of `spring-boot-starter-tomcat`.
- **CVE count:** 53.
- **CVEs and scores:**

**Critical — 17**

- CVE-2024-50379 — 9.8.
- CVE-2024-56337 — 9.8.
- CVE-2025-24813 — 9.8.
- CVE-2025-31651 — 9.8.
- CVE-2026-41293 — 9.8.
- CVE-2026-43512 — 9.8.
- CVE-2026-65905 — 9.8.
- CVE-2025-55754 — 9.6.
- CVE-2025-66614 — 9.1.
- CVE-2026-29145 — 9.1.
- CVE-2026-43515 — 9.1.
- CVE-2026-53434 — 9.1.
- CVE-2026-55276 — 9.1.
- CVE-2026-59083 — 9.1.
- CVE-2026-59084 — 9.1.
- CVE-2026-65182 — 9.1.
- CVE-2026-68525 — 9.1.

**High — 24**

- CVE-2025-49124 — 8.4.
- CVE-2026-65183 — 8.1.
- CVE-2026-66422 — 8.1.
- CVE-2026-68569 — 8.1.
- CVE-2025-31650 — 7.5.
- CVE-2025-48988 — 7.5.
- CVE-2025-48989 — 7.5.
- CVE-2025-49125 — 7.5.
- CVE-2025-52520 — 7.5.
- CVE-2025-53506 — 7.5.
- CVE-2025-55752 — 7.5.
- CVE-2026-24734 — 7.5.
- CVE-2026-24880 — 7.5.
- CVE-2026-29146 — 7.5.
- CVE-2026-34483 — 7.5.
- CVE-2026-34487 — 7.5.
- CVE-2026-41284 — 7.5.
- CVE-2026-43513 — 7.5.
- CVE-2026-65927 — 7.5.
- CVE-2026-68763 — 7.5.
- CVE-2025-46701 — 7.3.
- CVE-2026-42498 — 7.3.
- CVE-2026-53404 — 7.3.
- CVE-2026-55957 — 7.3.

**Medium — 10**

- CVE-2026-73180 — 6.8.
- CVE-2025-55668 — 6.5.
- CVE-2026-34500 — 6.5.
- CVE-2026-55955 — 6.5.
- CVE-2026-55956 — 6.5.
- CVE-2026-25854 — 6.1.
- CVE-2026-50229 — 6.1.
- CVE-2024-54677 — 5.3.
- CVE-2025-61795 — 5.3.
- CVE-2026-66299 — 5.3.

**Low — 2**

- CVE-2026-24733 — 3.7.
- CVE-2026-43514 — 3.7.

- **Fixed version:** The report lists numerous fixed 10.1.x releases. The 10.1 line should move beyond the latest affected boundary; 10.1.58 or later is a reasonable safe target if available and managed by a compatible Spring Boot release.
- **Recommended upgrade:** Prefer Spring Boot 3.5.16 or later 3.5.x, which should manage a maintained Tomcat 10.1 patch. Do not move to Tomcat 11 manually unless the Boot architecture is migrated.
- **Java 17 / Spring Boot 3.2 compatibility:** Tomcat 10.1 and Java 17 are compatible. Later 10.1 patches remain in the Servlet namespace expected by Spring Boot 3.
- **Application relevance:** High. Embedded Tomcat directly handles external HTTP traffic. Some CVEs depend on features such as HTTP/2, WebDAV, PUT handling, JSP, JNDI, session behavior, or reverse-proxy deployments.
- **Confirmation:** Confirmed package presence and runtime use. Individual exploitability depends on enabled features and exposure. Critical entries should not be dismissed merely because the app is small.

## Overall Vulnerability Relevance

The 102 unique CVEs are not all equally relevant:

- **Highest concern:** Jackson Databind and embedded Tomcat.
- **Framework concern:** Spring Core and Spring Web 6.1.15.
- **Persistence concern:** Spring Data JPA 3.2.12 and the Spring Boot starter packaging.
- **Lower concern:** Angus Activation and Log4j API; mail and Log4j Layout features are not evident in this application.
- **Needs vendor verification:** Hibernate Validator CVE-2025-15104; the report does not provide a precise fixed artifact version.

The scan also contains CPE ambiguity. Duplicates should not be counted as independent vulnerabilities:

- `spring-core` and `spring-web` repeat the Spring Framework findings.
- `spring-boot-starter-data-jpa` is a packaging artifact whose CVE is attributed to Spring Data JPA internals.

A high or critical CPE finding is not automatically exploitable. Confirmed facts are package presence and version, active runtime use for Tomcat/Spring/Jackson, and NVD version ranges. Exploitability depends on request features and deployment configuration.

## Java 17 and Spring Boot Compatibility

- Spring Boot 3.5.16 is the first recommended framework upgrade line to evaluate. It is in the Java 17/Boot 3 generation and avoids the Boot 4 migration.
- Do not move directly to Spring Boot 4.2.1 as part of this remediation. It may introduce dependency, Jakarta, configuration, and test migration changes outside the current scope.
- Spring Framework 6.2, Spring Data 2025.0, Jackson 2.x, Tomcat 10.1, and Hibernate Validator 8/9 compatibility must be validated by the complete Maven suite.
- Do not pin individual framework modules independently unless a BOM-managed upgrade is insufficient. Mixing Spring Framework 6.1 and 6.2 modules can cause binary and dependency drift.

## OSS Index HTTP 401 Analysis

The HTTP 401 is separate from the NVD database update lock and does not invalidate the NVD findings already written to the report.

The OSS Index endpoint returned Unauthorized, indicating the supplemental analyzer is anonymous, unauthenticated, or using invalid/expired credentials.

Required remediation is one of:

1. Configure a valid Sonatype OSS Index username/token and Maven server credentials.
2. Use Dependency-Check properties or Maven settings for a valid OSS Index account.
3. Temporarily disable only `ossIndexAnalyzerEnabled` to run an NVD/NVD+CISA-only scan.

Disabling OSS Index is useful for a successful report but must be disclosed because it removes OSS Index supplemental findings.

No credential value or secret should be stored in `pom.xml` or source files.

## Prioritized Remediation Plan

### Priority 1 — Framework and runtime upgrade

- Upgrade Spring Boot to a maintained 3.5.x release, preferably 3.5.16 or a later patch selected after compatibility verification.
- This should upgrade Spring Framework, Spring Data JPA, Jackson, Hibernate Validator, Tomcat, and Log4j-related managed dependencies together.
- Preserve existing API endpoints and run all 14 tests.

### Priority 2 — Tomcat

- Ensure embedded Tomcat reaches a maintained 10.1.x patched release.
- Disable unused management endpoints/features and review deployment-specific exposure.
- Test HTTP request handling and multipart behavior.

### Priority 3 — Jackson and JSON deserialization

- Upgrade Jackson through the Spring Boot BOM before any manual pin.
- Retain DTO-only deserialization and reject unknown properties as already configured.
- Add tests for malicious or unexpected JSON structures if dependency upgrade documentation identifies a relevant data-binding risk.

### Priority 4 — Spring Framework MVC/JPA

- Use the patched Spring Framework 6.2 line managed by Spring Boot 3.5.
- Verify JPA repository methods and request parameter binding.
- Retain exact role filtering and no pagination.

### Priority 5 — Validation, logging, and dormant dependencies

- Review Hibernate Validator after the BOM upgrade and rescan for CVE-2025-15104.
- Upgrade Log4j API to a patched 2.25.5+ or managed release.
- Upgrade Angus Activation to 2.0.4+ if it remains in the dependency tree.
- No mail, Log4j Layout, or Angus SMTP functionality is required for this application.

## Recommended Safe Upgrade Targets

| Dependency | Current | Recommended target |
|---|---:|---|
| Spring Boot BOM | 3.2.12 | 3.5.16 or later maintained 3.5.x |
| Spring Framework 6.1 modules | 6.1.15 | Spring 6.2.x managed by 3.5.x |
| Spring Data JPA | 3.2.12 | 3.5.14+ managed by 3.5.x |
| Jackson Databind | 2.15.4 | Patched 2.21.5+ or BOM-managed 2.x |
| Tomcat Embedded | 10.1.33 | Patched 10.1.58+ or BOM-managed maintained 10.1.x |
| Log4j API | 2.21.1 | 2.25.5+ or BOM-managed patched 2.x |
| Angus Activation | 2.0.2 | 2.0.4+ if retained |
| Hibernate Validator | 8.0.1.Final | BOM-managed patched 8.x, subject to vendor advisory |

These targets require approval and a clean build/test rescan before implementation.

## Outstanding Risks

- 102 unique CVEs remain recorded in the report; 9 dependency entries are vulnerable at the package level.
- Spring and Tomcat CVEs include findings that require specific features or request conditions.
- OSS Index credentials remain unresolved and the OSS Index supplement is incomplete.
- Dependency upgrades can change framework behavior or tests and must not be applied without approval.
- Existing API and architecture remain unchanged in this analysis.

## Post-Remediation Verification

The approved remediation was applied as a BOM upgrade:

- Spring Boot parent: `3.2.12` → `3.5.16`
- Spring Framework modules: `6.1.15` → `6.2.19`
- Spring Data JPA: `3.2.12` → `3.5.13`
- Jackson Databind: `2.15.4` → `2.21.4`
- Tomcat Embedded Core: `10.1.33` → `10.1.55`
- Log4j API: `2.21.1` → `2.24.3`
- Hibernate Validator: `8.0.1.Final` → `8.0.3.Final`
- Angus Activation: `2.0.2` → `2.0.3`

A clean Maven verification after the upgrade passed all 14 tests:

- 10 integration tests passed
- 3 service tests passed
- 1 application-context test passed
- 0 failures, 0 errors, 0 skipped

The post-upgrade NVD-only Dependency-Check scan completed successfully with OSS Index disabled for the scan. The report now identifies:

- 8 vulnerable dependency entries
- 47 unique CVE identifiers

The upgrade removed 1 vulnerable dependency entry and reduced unique CVEs from 102 to 47 in the generated NVD report. Remaining vulnerable entries are:

- Angus Activation 2.0.3 — 1 CVE
- Hibernate Validator 8.0.3.Final — 1 CVE
- Jackson Databind 2.21.4 — 1 CVE
- Log4j API 2.24.3 — 7 CVEs
- Spring Core 6.2.19 — 17 CVEs
- Spring Data JPA 3.5.13 — 1 CVE
- Spring Web 6.2.19 — 17 CVEs
- Tomcat Embedded Core 10.1.55 — 19 CVEs

Remaining findings require continuing vendor-version review. Several CVEs are Spring Framework CPE matches that require condition-specific exploitability review, while Tomcat findings include server features and deployment configurations not all enabled by this application.

The OSS Index HTTP 401 remains separate and can be resolved by supplying credentials or a valid server configuration. It was disabled for the successful NVD-only verification; it has not been added to the project source or configured with secrets.

# Final Remaining-CVE Analysis After Spring Boot 3.5.16

### 1. Angus Activation 2.0.3

- **Dependency type:** Transitive runtime dependency of JAXB/Hibernate JPA infrastructure.
- **Severity:** Medium — 1 CVE.
- **CVE:** CVE-2025-7962, CVSS 7.5.
- **Fixed version:** The CVE range indicates 2.0.4+ fixes the matching issue.
- **Current availability:** Maven Central did not expose a stable 2.0.4 release during verification; 2.0.3 is the latest stable 2.0.x release found.
- **Application relevance:** Low. The application does not implement SMTP or email delivery. The finding is package-level evidence of Jakarta Mail/SMTP injection risk and does not establish a reachable route.
- **Recommendation:** No standalone upgrade is available yet. Keep the BOM-managed 2.0.3 and rescan after a compatible Angus release is published.

### 2. Hibernate Validator 8.0.3.Final

- **Dependency type:** Transitive compile dependency of `spring-boot-starter-validation`.
- **Severity:** Medium — 1 CVE.
- **CVE:** CVE-2025-15104, CVSS 5.3.
- **Fixed version:** The report's description identifies Nu Html Checker behavior, not Hibernate Validator behavior. It does not provide a credible Hibernate Validator fixed version.
- **Application relevance:** Conditional/low-confidence. Jakarta Bean Validation is used for REST request DTOs, but the reported restriction-bypass affects Nu Html Checker SSRF behavior, not the normal use of Bean Validation constraints.
- **Recommended action:** Treat as a likely CPE/vendor false-positive or mismatched package classification until an authoritative Hibernate Validator advisory is confirmed. No immediate version change is necessary; remain on the Spring Boot 3.5 BOM-managed version.

### 3. Jackson Databind 2.21.4

- **Dependency type:** Transitive compile/runtime dependency of `spring-boot-starter-web` and `spring-boot-starter-json`.
- **Severity:** Medium — 1 CVE.
- **CVE:** CVE-2026-54515, CVSS 5.3.
- **Fixed version:** 2.21.5 or 2.18.9+ in compatible Jackson 2 lines.
- **Compatible target found:** Jackson Databind 2.21.10 is available in the compatible 2.21.x line.
- **Application relevance:** High. Jackson is active in REST request deserialization and response serialization.
- **Applicability:** The specific CVE concerns restored ignored-property restrictions in a case-insensitive property configuration. This project does not add `@JsonIgnoreProperties` or case-insensitive property annotations to its DTOs, so exploitability is likely limited, but the dependency remains in a live JSON path.
- **Recommendation:** Upgrade only if Jackson 2.21.10 can be adopted through the Spring Boot BOM or a scoped BOM/property override; verify JSON tests afterward.

### 4. Apache Log4j API 2.24.3

- **Dependency type:** Transitive compile dependency through Spring Boot logging.
- **Severity:** Medium — 7 CVEs.
- **CVEs:** CVE-2026-34478, CVE-2026-34479, CVE-2026-34480, CVE-2025-68161, CVE-2026-34477, CVE-2026-34481, CVE-2026-49844.
- **CVSS:** 7.5 for CVE-2026-34478, 34479, 34480, 34481; 5.9 for 34477 and 49844; 4.8 for 2025-68161.
- **Fixed versions:** Most API/Core layout findings are fixed in 2.25.4 or 2.25.5. CVE-2026-49844 specifically requires 2.25.5 or later.
- **Compatible target found:** Log4j API 2.25.6 is available in the 2.x line.
- **Application relevance:** Low to medium. The application uses SLF4J/Logback and does not configure Log4j Core, RFC5424Layout, Socket Appender, JsonTemplateLayout, or MapMessage JSON output. CVE-2026-49844 is API-level, but no matching MapMessage serialization route is visible.
- **Recommendation:** No source-code change. Prefer a later Spring Boot maintenance/BOM release that manages a patched 2.25.x Log4j API. If no compatible BOM release exists, pin only `log4j-api` and `log4j-to-slf4j` consistently to 2.25.6, but do not add Log4j Core to the application.

### 5. Spring Core 6.2.19

- **Dependency type:** Transitive compile dependency of Spring Web, JPA, validation, test, and Boot starters.
- **Severity:** 17 CVE associations in this entry:
  - Critical: 6.
  - High: 6.
  - Medium: 4.
  - Low: 1.
- **Critical CVEs:** CVE-2026-47884, CVE-2026-47890, CVE-2026-47891, CVE-2026-47892, CVE-2026-59313, CVE-2026-59283.
- **Fixed version:** The report identifies 6.2.20+ for the affected 6.2.x range.
- **Application relevance:** Mixed. The application uses Spring MVC, Jackson, JPA, validation, bean data binding, exception handling, and embedded Tomcat. Relevant concerns include MVC request handling and data binding. Not applicable concerns include XSLT view rendering, WebFlux, Aalto XML parsing, RSocket, Jetty 12 reactive adapters, JMS gadget deserialization, and FreeMarker unless those features are added.
- **Availability:** Maven Central metadata did not expose Spring 6.2.20 at this time; the detected latest compatible 6.2.x release was 6.2.19.
- **Recommendation:** Upgrade through the next maintained Spring Boot 3.5 patch/BOM that supplies a fixed Spring 6.2.x line. Do not manually mix framework module versions.

### 6. Spring Data JPA 3.5.13

- **Dependency type:** Transitive compile dependency of `spring-boot-starter-data-jpa`.
- **Severity:** Medium — 1 CVE.
- **CVE:** CVE-2026-47834, CVSS 6.5.
- **Fixed version:** 3.5.14+.
- **Application relevance:** Medium. The project exposes repository-derived CRUD operations but no exposed Sort/property-path parameters. The described payload bypass is not directly reachable through the current endpoints.
- **Availability:** Maven Central metadata did not expose 3.5.14 at the time of verification; 3.5.13 is the managed version in this Boot line.
- **Recommendation:** Monitor for a later Spring Boot 3.5 maintenance release containing Spring Data JPA 3.5.14+. No immediate source or API change is required.

### 7. Spring Web 6.2.19

- **Dependency type:** Transitive compile/runtime dependency of `spring-boot-starter-web`.
- **Severity:** 17 CVE associations:
  - Critical: 6.
  - High: 6.
  - Medium: 4.
  - Low: 1.
- **Fixed version:** Spring Framework 6.2.20+ for the affected 6.2.x CVEs.
- **Application relevance:** Higher than Spring Core in isolation because this application actually uses Spring MVC and HTTP request handling. Relevant areas include MVC request binding, view/render behavior, URL handling, response/error rendering, and static resources. Not applicable areas include WebFlux, RSocket, WebSocket, Jetty 12 reactive adapter, FreeMarker, Aalto XML, and XSLT features not used by this project.
- **Availability:** 6.2.20 was not available in Maven Central metadata at verification time.
- **Recommendation:** Obtain it through a later Spring Boot 3.5 maintenance/BOM update rather than a standalone Spring Web override.

### 8. Tomcat Embedded Core 10.1.55

- **Dependency type:** Transitive compile/runtime dependency of `spring-boot-starter-tomcat`.
- **Severity:** 19 CVE associations:
  - Critical: 8.
  - High: 6.
  - Medium: 5.
- **Fixed versions:** Most findings require at least 10.1.56 or 10.1.58; some require 10.1.58 specifically.
- **Compatible target found:** 10.1.63 is the latest stable 10.1.x release found in Maven metadata.
- **Application relevance:** High. Embedded Tomcat receives all application HTTP traffic.
- **Not applicable findings:** Unix domain socket race, DIGEST or CLIENT-CERT authentication, WebSocket session replay, cluster encryption, rewrite valve, SSRF-style examples, JSP/authentication constraints, and example applications are not configured or present. Remaining constraint, HTTP/2, resource-consumption, and request parsing findings should be considered relevant until verified otherwise.
- **Recommendation:** Prioritize a compatible Tomcat 10.1.63 upgrade through a maintained Spring Boot/BOM release or an approved property/managed override. Re-run HTTP, multipart, and REST tests after the upgrade.

## Severity Summary for Remaining Report Entries

| Dependency | Critical | High | Medium | Low | Total findings |
|---|---:|---:|---:|---:|---:|
| Angus Activation | 0 | 0 | 1 | 0 | 1 |
| Hibernate Validator | 0 | 0 | 1 | 0 | 1 |
| Jackson Databind | 0 | 0 | 1 | 0 | 1 |
| Log4j API | 0 | 0 | 7 | 0 | 7 |
| Spring Core | 6 | 6 | 4 | 1 | 17 |
| Spring Data JPA | 0 | 0 | 1 | 0 | 1 |
| Spring Web | 6 | 6 | 4 | 1 | 17 |
| Tomcat Embedded Core | 8 | 6 | 5 | 0 | 19 |

The table reports 64 dependency/CVE associations. The JSON report has 47 unique CVE identifiers because Spring Core and Spring Web overlap and duplicate findings are repeated across related package entries.

## Vulnerabilities Not Applicable or Likely False Positives

1. Angus Activation SMTP injection: not applicable to the current application because it sends no email and exposes no SMTP routes.
2. Hibernate Validator Nu Html Checker SSRF restriction bypass: likely CPE/package false positive; this application uses Bean Validation constraints, not Nu Html Checker or an HTML validation endpoint.
3. Spring WebFlux, RSocket, WebSocket, Jetty 12 adapter, Aalto XML, and JMS findings: not applicable unless the project uses those modules; this application uses Spring MVC, JPA, and embedded Tomcat.
4. FreeMarker, XsltView, UrlFileNameViewController, and JSP findings: not applicable; no FreeMarker, JSTL/JSP, XSLT, or those view controllers are implemented.
5. Tomcat Unix sockets, DIGEST/CLIENT-CERT authentication, cluster encryption, rewrite valve, and examples: not applicable unless explicitly configured; the application uses no authentication and no cluster configuration.
6. Log4j layouts, Socket Appender, JSON layout, and Log4j Core CVEs: mostly not applicable because the application is using Spring Boot/Logback and does not configure those layouts or appenders.

The remaining applicable-risk set is still primarily Spring MVC/Core data binding, Tomcat HTTP processing, Jackson JSON data binding, and JPA sort/data binding. Authentication and authorization are outside scope and should not be added merely to mitigate framework findings.

## Java 17 and Spring Boot 3.5.16 Compatibility

- Tomcat 10.1.63 remains Java 17-compatible and belongs to the same Servlet/Tomcat 10.1 line used by Spring Boot 3.5.
- Jackson 2.21.10 belongs to Jackson 2.x and is compatible with Java 17 and the Boot 3.5 JSON setup.
- Log4j API 2.25.6 is Java 17-compatible and remains in Log4j 2, but it should be aligned with the Boot-managed logging BOM rather than mixed independently.
- Spring Framework 6.2.20 is Java 17-compatible but is not currently visible in the Maven metadata for the approved Boot 3.5 line.
- Spring Data JPA 3.5.14 is Java 17-compatible but was not visible in Maven metadata; it must arrive through a later Boot maintenance/BOM release.
- Hibernate Validator 8.0.6.Final is Java 17-compatible and would remain in Jakarta Validation 3/Boot 3, but the CVE appears likely misclassified and should not be upgraded solely for that finding without vendor confirmation.
- Angus Activation 2.0.4 is the report's fixed range, but no stable 2.0.4 Maven artifact was visible during verification.

## Targeted Remediation Verification

The targeted dependency remediation was applied using the approved Spring Boot 3.5.16 BOM plus compatible property-managed patches:

| Component | Upgraded from | Upgraded to |
|---|---:|---:|
| Spring Boot | 3.5.16 | 3.5.16 |
| Tomcat Embedded Core | 10.1.55 | 10.1.63 |
| Jackson Databind | 2.21.4 | 2.21.10 |
| Log4j API / to-SLF4J | 2.24.3 | 2.25.6 |
| Spring Data JPA | 3.5.13 | 3.5.13; fixed 3.5.14 was not available in Maven metadata |
| Spring Framework 6.2 modules | 6.2.19 | 6.2.19; fixed 6.2.20 was not available in Maven metadata |

Tomcat, Jackson, and Log4j findings were removed by the targeted remediation. No Spring, JPA, Hibernate Validator, or Angus package needed an explicit standalone override because no fixed BOM-managed version was available in Maven Central metadata for the approved compatibility line.

### Test Verification

A clean `mvn clean verify` completed successfully after remediation:

- Integration tests: 10 passed
- Service unit tests: 3 passed
- Application context test: 1 passed
- Total: 14 passed, 0 failed, 0 errors, 0 skipped

The dependency tree confirms Java 17-compatible BOM-managed versions:

- Tomcat Embedded Core 10.1.63
- Jackson Databind 2.21.10
- Log4j API 2.25.6
- Spring Core/Web 6.2.19
- Spring Data JPA 3.5.13
- Hibernate Validator 8.0.3.Final
- Angus Activation 2.0.3

### Remaining Dependency-Check Results

The NVD-only post-remediation scan reports:

- 45 dependencies scanned
- 5 vulnerable dependency entries
- 20 unique CVE identifiers

Remaining entries:

- `angus-activation-2.0.3.jar`: 1 CVE — CVE-2025-7962, Medium, CVSS 7.5.
- `hibernate-validator-8.0.3.Final.jar`: 1 CVE — CVE-2025-15104, Medium, CVSS 5.3.
- `spring-core-6.2.19.jar`: 17 CVE associations.
- `spring-data-jpa-3.5.13.jar`: 1 CVE — CVE-2026-47834, Medium, CVSS 6.5.
- `spring-web-6.2.19.jar`: 17 CVE associations.

Spring Core and Spring Web repeat the same 17-framework-CVE association set. The JSON report's 20 unique count includes those shared findings plus the Angus, Hibernate, and Spring Data entries.

### Application Applicability

- Tomcat: findings removed after upgrade to 10.1.63.
- Jackson: findings removed after upgrade to 2.21.10.
- Log4j API: findings removed after upgrade to 2.25.6.
- Spring Core/Web: runtime applies to Spring MVC and data binding. Fixed 6.2.20+ versions were unavailable in Maven metadata for the approved 3.5 line, so remaining findings are unresolved at source level.
- Spring Data JPA: fixed 3.5.14+ was unavailable. Current endpoints do not expose arbitrary Sort/property paths, reducing current exploitability.
- Hibernate Validator: likely CPE/vendor mismatch for Nu Html Checker behavior. The package is actively used for REST validation, but no confirmed exploit route was identified.
- Angus Activation: package is transitive runtime dependency; no SMTP or email functionality exists in scope, so current reachability is not confirmed.

## Remaining Remediation Actions

1. Monitor for a Spring Boot 3.5 maintenance/BOM release that manages Spring Framework 6.2.20+ and Spring Data JPA 3.5.14+.
2. Upgrade Spring Framework and Spring Data JPA together through that future BOM; do not mix standalone 6.1/6.2 or 3.5 module versions.
3. Investigate vendor advisories for CVE-2025-15104 to confirm whether Hibernate Validator 8.0.3 is falsely matched or requires a future patched release.
4. Keep Angus Activation 2.0.3 until a stable compatible 2.0.4+ artifact is available and BOM-managed.
5. Re-run the 14-test suite and Dependency-Check after future framework or BOM upgrades.
6. Resolve Sonatype OSS Index credentials or explicitly retain NVD-only scan configuration; the OSS Index supplementary scan remains unavailable.

No application source code or architecture was changed during this remediation.
