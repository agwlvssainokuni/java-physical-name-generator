# AI-DLC State Tracking

## Project Information
- **Project Type**: Greenfield
- **Start Date**: 2026-08-10T08:06:10Z
- **Current Stage**: CONSTRUCTION - Build and Test (awaiting user approval to proceed to Operations)

## Execution Plan Summary
- **Total Stages**: Workspace Detection, Requirements Analysis, Workflow Planning (done/in progress) + Application Design, Units Generation + per-unit Functional Design, NFR Requirements, NFR Design, Code Generation (x3 units: core/cli/web) + Build and Test
- **Stages to Execute**: Application Design, Units Generation, Functional Design, NFR Requirements, NFR Design, Code Generation, Build and Test
- **Stages to Skip**: Reverse Engineering (greenfield), User Stories (single technical persona, requirements already clear), Infrastructure Design (no cloud/infrastructure in scope)
- **Plan document**: `aidlc-docs/inception/plans/execution-plan.md`

## Workspace State
- **Existing Code**: No
- **Reverse Engineering Needed**: No
- **Workspace Root**: . (project directory root)

## Code Location Rules
- **Application Code**: Workspace root (NEVER in aidlc-docs/)
- **Documentation**: aidlc-docs/ only
- **Structure patterns**: See construction/code-generation.md Critical Rules

## Project-Specific Rules (from user)
- Document file paths must be written relative to the project directory root — never absolute/full paths.
- Commit frequently: per Step, or per Item when a Step is long; commit whenever audit.md / aidlc-state.md are updated.
- AI proposes commits proactively, but must always ask for explicit user approval before running `git commit`.
- Commit messages must be written in Japanese.

## Extension Configuration
| Extension | Enabled | Decided At |
|---|---|---|
| security-baseline | Yes | Requirements Analysis |
| resiliency-baseline | No | Requirements Analysis |
| property-based-testing | Yes (full enforcement) | Requirements Analysis |

## Discussion Summary (pre-workflow, informs Requirements Analysis)
- **Purpose**: Convert Japanese logical names into physical names (DB physical names, and Java class/method/variable names).
- **Output case styles**: camelCase, CamelCase, snake_case, SNAKE_CASE, kebab-case, KEBAB-CASE (6 styles; one selected per invocation).
- **Word segmentation**: Longest-match segmentation against the dictionary.
- **Unknown word handling**: Fallback to romaji (romanized) conversion.
- **Dictionary**: Japanese <-> English basic dictionary, held as external files (properties/CSV).
- **Delivery form**: Library core + CLI + Web UI + JSON API.
- **Build tool**: Gradle (multi-module: core/cli/web).
- **CLI technology**: Spring Boot.
- **Web UI technology**: Spring Boot + Thymeleaf (server-side rendered form).
- **JSON API**: `POST /api/convert` with `{input, case}` -> `{input, output}`; returns only the requested case (unified with CLI/Web behavior).
- **CLI/Web I/O format**: One logical name per line as input; each line gets the physical name appended. Delimiter is configurable via option/parameter.
- **CLI input**: Positional arguments, multiple files allowed; falls back to stdin if no files given.
- **CLI output**: `--output` option (or similar); defaults to stdout if omitted.
- **Java version**: Java 25 (LTS).
- **Multi-candidate dictionary resolution**: First match wins, by in-dictionary priority/order.
- **Invalid identifier output**: Passed through as-is, no validation.
- **DB-specific constraints (length/reserved words)**: Not considered.
- **Dictionary encoding**: UTF-8.
- **Alphanumeric handling**: Dictionary entries may include alphanumeric words; matched via the same longest-match segmentation; unmatched alphanumeric substrings are passed through unchanged.
- **Auth for Web UI/API**: Not required.
- **Scale**: Small (dictionary in the hundreds-to-thousands of words; batches of hundreds of lines).
- **Base package**: `cherry.pnamegen` (Application Design).
- **Units**: core (library), cli (Spring Boot executable jar), web (Spring Boot executable jar); cli/web depend only on core via Gradle project dependency; core has no dependencies (Units Generation).
- **Gradle DSL**: Kotlin DSL (`build.gradle.kts`) (Units Generation).
- **Sub-package layout within each module**: Deferred to Code Generation stage (user decision).
- **No `final` on classes/methods (project-wide)**: To keep classes AOP-proxyable by Spring (CGLIB), do not mark class or method declarations `final`. Field-level `final` is unaffected and still used. Applies to core, cli, and web.
- **Dependency version management (project-wide)**: Use the `io.spring.dependency-management` Gradle plugin; version numbers are centralized in the root project's `dependencyManagement` block. Applies to core and will apply to cli/web as well (revises core's initial NFR Requirements Q5 answer of plain Gradle dependency locking).
- **JUnit version pinning caveat**: Spring Boot's BOM pins its own consistent JUnit version (unified jupiter/platform versioning, e.g. 6.0.3). Do NOT pin junit-jupiter/junit-platform-launcher versions in the shared root `subprojects{}` dependencyManagement block, since that clashes with Spring Boot's BOM for cli/web and causes test-discovery failures. Those JUnit pins live only in `core/build.gradle.kts` (core has no Spring BOM to inherit from); cli/web let Spring Boot's BOM manage JUnit versions.
- **JPMS is non-functional at runtime for Spring Boot apps (cli/web)**: Empirically confirmed via core dictionary: cli's `module-info.java` compiles and the bootJar runs, but `getModule().isNamed()` is `false` at runtime — Spring Boot's fat-jar `LaunchedClassLoader` ignores module-info entirely. module-info.java is kept in cli (user's choice) as a formality only, with no actual encapsulation effect. Expect the same for web.
- **jqwik + JUnit Jupiter extensions don't mix**: `@TempDir` (and other JUnit Jupiter `@ExtendWith` parameter resolvers) cannot be used as `@ForAll`-adjacent parameters in jqwik `@Property` methods, since jqwik is a separate JUnit Platform TestEngine. Manage temp files manually inside `@Property` methods when needed.

## Stage Progress

### INCEPTION PHASE
- [x] Workspace Detection — Completed 2026-08-10T08:06:10Z (Greenfield)
- [ ] Reverse Engineering — Skipped (Greenfield project)
- [x] Requirements Analysis — Completed 2026-08-10T09:31:36Z
- [ ] User Stories — Skipped (single technical persona, requirements already clear)
- [x] Workflow Planning — Completed 2026-08-10T10:51:37Z
- [x] Application Design — Completed 2026-08-10T11:13:54Z
- [x] Units Generation — Completed 2026-08-10T11:20:29Z (units: core/cli/web; Gradle Kotlin DSL; base package `cherry.pnamegen`)

### CONSTRUCTION PHASE (development order: core -> cli -> web)

#### Unit: core
- [x] Functional Design — Completed 2026-08-10T11:41:17Z
- [x] NFR Requirements — Completed 2026-08-10T11:52:44Z (revised: io.spring.dependency-management plugin, project-wide)
- [x] NFR Design — Completed 2026-08-10T12:03:47Z
- [ ] Infrastructure Design — SKIP (no cloud/infrastructure in scope)
- [x] Code Generation — Completed 2026-08-10T15:21:32Z (module-info export fix + final removal per review)

#### Unit: cli
- [x] Functional Design — Completed 2026-08-10T15:41:09Z
- [x] NFR Requirements — Completed 2026-08-10T16:11:29Z
- [x] NFR Design — Completed 2026-08-10T18:13:04Z
- [ ] Infrastructure Design — SKIP (no cloud/infrastructure in scope)
- [x] Code Generation — Completed 2026-08-10T22:03:27Z (JPMS confirmed non-functional at runtime for Spring Boot fat jars, kept as formality)

#### Unit: web
- [x] Functional Design — Completed 2026-08-10T22:40:37Z
- [x] NFR Requirements — Completed 2026-08-10T22:54:14Z
- [x] NFR Design — Completed 2026-08-10T23:02:27Z
- [ ] Infrastructure Design — SKIP (no cloud/infrastructure in scope)
- [x] Code Generation — Completed 2026-08-10T23:32:17Z (includes DRY refactor of core/cli; fixed CSRF-blocking-API bug and download charset bug found during manual smoke testing)

- [x] Build and Test — Completed 2026-08-11T08:47:00Z (74/74 tests pass; build successful)

### OPERATIONS PHASE
- [ ] Operations — Placeholder
