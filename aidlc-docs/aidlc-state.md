# AI-DLC State Tracking

## Project Information
- **Project Type**: Greenfield
- **Start Date**: 2026-08-10T08:06:10Z
- **Current Stage**: INCEPTION - Requirements Analysis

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
- **security-baseline**: Not yet decided (opt-in question pending in Requirements Analysis)
- **resiliency-baseline**: Not yet decided (opt-in question pending in Requirements Analysis)
- **property-based-testing**: Not yet decided (opt-in question pending in Requirements Analysis)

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

## Stage Progress

### INCEPTION PHASE
- [x] Workspace Detection — Completed 2026-08-10T08:06:10Z (Greenfield)
- [ ] Reverse Engineering — Skipped (Greenfield project)
- [ ] Requirements Analysis — In Progress
- [ ] User Stories — Not yet assessed
- [ ] Workflow Planning — Not started
- [ ] Application Design — Not yet assessed
- [ ] Units Generation — Not yet assessed

### CONSTRUCTION PHASE
- [ ] Per-Unit Loop — Not started
- [ ] Build and Test — Not started

### OPERATIONS PHASE
- [ ] Operations — Placeholder
