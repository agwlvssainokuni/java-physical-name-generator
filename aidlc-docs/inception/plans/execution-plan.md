# Execution Plan

## Detailed Analysis Summary

### Transformation Scope
- **Type**: Greenfield — new project, not a transformation of existing code.
- **Primary Changes**: Build a new Java system consisting of a core conversion library, a CLI, a Web UI, and a JSON API, all delivered from a single Gradle multi-module repository (core / cli / web).

### Change Impact Assessment
- **User-facing changes**: Yes — new CLI commands, a new Web UI form, and a new JSON API endpoint for developers/operators who need to convert Japanese logical names into physical names.
- **Structural changes**: Yes — establishing the initial multi-module project structure (core/cli/web) from scratch.
- **Data model changes**: Minor — a dictionary entry model (Japanese term, English term, optional priority) backed by external property/CSV files; no persistent database.
- **API changes**: Yes — new `POST /api/convert` JSON endpoint.
- **NFR impact**: Yes — security-baseline extension applies to the Web UI/API surface; property-based-testing extension applies to the core conversion logic.

### Risk Assessment
- **Risk Level**: Low — greenfield project with no existing consumers, no production deployment yet, and a well-scoped, already-clarified requirement set.
- **Rollback Complexity**: Easy — nothing in production; rollback is simply not merging/releasing.
- **Testing Complexity**: Moderate — the core algorithm (longest-match segmentation, multi-candidate resolution, romaji fallback, case conversion) has enough logical complexity to warrant property-based testing, but the overall system has no external integrations or stateful components.

## Workflow Visualization

```mermaid
flowchart TD
    Start(["User Request"])

    subgraph INCEPTION["INCEPTION PHASE"]
        WD["Workspace Detection<br/><b>COMPLETED</b>"]
        RE["Reverse Engineering<br/><b>SKIPPED</b>"]
        RA["Requirements Analysis<br/><b>COMPLETED</b>"]
        US["User Stories<br/><b>SKIPPED</b>"]
        WP["Workflow Planning<br/><b>IN PROGRESS</b>"]
        AD["Application Design<br/><b>EXECUTE</b>"]
        UG["Units Generation<br/><b>EXECUTE</b>"]
    end

    subgraph CONSTRUCTION["CONSTRUCTION PHASE"]
        FD["Functional Design<br/><b>EXECUTE</b>"]
        NFRA["NFR Requirements<br/><b>EXECUTE</b>"]
        NFRD["NFR Design<br/><b>EXECUTE</b>"]
        ID["Infrastructure Design<br/><b>SKIP</b>"]
        CG["Code Generation<br/><b>EXECUTE</b>"]
        BT["Build and Test<br/><b>EXECUTE</b>"]
    end

    subgraph OPERATIONS["OPERATIONS PHASE"]
        OPS["Operations<br/><b>PLACEHOLDER</b>"]
    end

    Start --> WD
    WD --> RA
    RA --> WP
    WP --> AD
    AD --> UG
    UG --> FD
    FD --> NFRA
    NFRA --> NFRD
    NFRD --> ID
    ID --> CG
    CG --> BT
    BT -.-> OPS
    BT --> End(["Complete"])

    style WD fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style RA fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style WP fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style CG fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style BT fill:#4CAF50,stroke:#1B5E20,stroke-width:3px,color:#fff
    style RE fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style US fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style ID fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style OPS fill:#BDBDBD,stroke:#424242,stroke-width:2px,stroke-dasharray: 5 5,color:#000
    style AD fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style UG fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style FD fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style NFRA fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style NFRD fill:#FFA726,stroke:#E65100,stroke-width:3px,stroke-dasharray: 5 5,color:#000
    style INCEPTION fill:#BBDEFB,stroke:#1565C0,stroke-width:3px,color:#000
    style CONSTRUCTION fill:#C8E6C9,stroke:#2E7D32,stroke-width:3px,color:#000
    style OPERATIONS fill:#FFF59D,stroke:#F57F17,stroke-width:3px,color:#000
    style Start fill:#CE93D8,stroke:#6A1B9A,stroke-width:3px,color:#000
    style End fill:#CE93D8,stroke:#6A1B9A,stroke-width:3px,color:#000

    linkStyle default stroke:#333,stroke-width:2px
```

### Text Alternative

```
INCEPTION PHASE
- Workspace Detection: COMPLETED
- Reverse Engineering: SKIPPED (greenfield)
- Requirements Analysis: COMPLETED
- User Stories: SKIPPED (single technical persona, requirements already clear)
- Workflow Planning: IN PROGRESS (this stage)
- Application Design: EXECUTE
- Units Generation: EXECUTE

CONSTRUCTION PHASE (per unit)
- Functional Design: EXECUTE
- NFR Requirements: EXECUTE
- NFR Design: EXECUTE
- Infrastructure Design: SKIP
- Code Generation: EXECUTE (always)

Build and Test: EXECUTE (always, after all units complete)

OPERATIONS PHASE
- Operations: PLACEHOLDER
```

## Phases to Execute

### INCEPTION PHASE
- [x] Workspace Detection (COMPLETED)
- [x] Reverse Engineering (SKIPPED — greenfield project)
- [x] Requirements Analysis (COMPLETED)
- [x] User Stories (SKIPPED)
  - **Rationale**: Single technical user persona (developers/operators), no competing user workflows, and requirements were already clarified in detail through the Requirements Analysis Q&A. No acceptance-criteria ambiguity remains that stories would resolve.
- [x] Workflow Planning (IN PROGRESS — this document)
- [ ] Application Design — **EXECUTE**
  - **Rationale**: This is a new system requiring definition of new components/services (conversion engine, dictionary access, segmentation, case formatting, romaji fallback, CLI command, web controller, API controller) and how they depend on each other across the core/cli/web modules.
- [ ] Units Generation — **EXECUTE**
  - **Rationale**: The system spans multiple Gradle modules (core, cli, web) with a new API endpoint and non-trivial conversion algorithm logic; decomposing into units of work with a clear dependency order (core before cli/web) is warranted.

### CONSTRUCTION PHASE
- [ ] Functional Design — **EXECUTE**
  - **Rationale**: The core conversion logic (longest-match segmentation over a mixed Japanese/alphanumeric dictionary, multi-candidate resolution, romaji fallback, case-style formatting) is business logic that needs explicit design, including property identification for PBT-01.
- [ ] NFR Requirements — **EXECUTE**
  - **Rationale**: security-baseline extension is enabled (input validation, HTTP security headers, error handling for the Web/API surface) and property-based-testing extension requires formal framework selection (PBT-09) at this stage.
- [ ] NFR Design — **EXECUTE**
  - **Rationale**: Follows from NFR Requirements — incorporate the selected security and PBT patterns into the design (e.g., security headers filter, validation approach, PBT test structure).
- [ ] Infrastructure Design — **SKIP**
  - **Rationale**: No cloud resources, deployment topology, or infrastructure-as-code are in scope — this is a locally buildable/runnable Java application with no specified infrastructure target.
- [ ] Code Generation — EXECUTE (ALWAYS)
  - **Rationale**: Implementation planning and code generation needed for all three units (core, cli, web).
- [ ] Build and Test — EXECUTE (ALWAYS)
  - **Rationale**: Build, unit/property-based test, and verification needed across all modules.

### OPERATIONS PHASE
- [ ] Operations — PLACEHOLDER
  - **Rationale**: Future deployment and monitoring workflows; not yet defined by AI-DLC.

## Unit Decomposition Preview (refined in Units Generation)
- **Unit 1 — core**: Dictionary loading, longest-match segmentation, multi-candidate resolution, romaji fallback, case-style formatting. No dependencies on other units.
- **Unit 2 — cli**: Spring Boot CLI wrapping `core`. Depends on Unit 1.
- **Unit 3 — web**: Spring Boot Web UI (Thymeleaf) + JSON API wrapping `core`. Depends on Unit 1.

Units 2 and 3 can be developed in parallel once Unit 1 is complete, since neither depends on the other.

## Estimated Timeline
- **Total Phases**: 2 remaining INCEPTION stages (Application Design, Units Generation) + 3 units through the CONSTRUCTION per-unit loop (Functional Design, NFR Requirements, NFR Design, Code Generation each) + Build and Test.
- **Estimated Duration**: Not time-boxed — AI-DLC stages proceed as each is approved; no fixed calendar estimate is provided.

## Success Criteria
- **Primary Goal**: A working Java 25 / Gradle multi-module system that converts Japanese logical names into physical names via library, CLI, Web UI, and JSON API, per `aidlc-docs/inception/requirements/requirements.md`.
- **Key Deliverables**: `core` library jar, `cli` executable, `web` Spring Boot application (UI + API), external dictionary files, unit tests + property-based tests, build/test instructions.
- **Quality Gates**: All functional requirements (FR1–FR5) implemented; applicable security-baseline rules compliant or documented N/A; property-based tests cover the identified core-logic properties; build and test instructions execute cleanly.
