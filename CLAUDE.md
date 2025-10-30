# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **Camunda BPM-based change management system** for oil and gas operations, managing engineering workflows across PID (Piping & Instrumentation Diagrams), 3D design, supply chain, and construction phases. The system orchestrates complex inter-process communication using BPMN workflows with signal and message events.

**Tech Stack:**
- Java 21
- Spring Boot 3.4.4
- Camunda BPM 7.23.0 (with REST API and web UI)
- H2 Database (file-based)
- Maven for build management
- Lombok for boilerplate reduction
- Groovy scripting support

## Development Commands

### Running the Application
```bash
mvn spring-boot:run
```
The application starts on port **8089** (configured in `src/main/resources/application.yaml`).

### Building the Project
```bash
mvn clean package
```

### Running Compiled JAR
```bash
java -jar target/oil-and-gas-change-management-system-1.0.0-SNAPSHOT.jar
```

### Accessing Camunda Web Interface
After starting the application:
- URL: `http://localhost:8089`
- Username: `demo`
- Password: `demo`

### Database Access
The H2 database file is stored at `./camunda-h2-database.mv.db` in the project root. To inspect:
```bash
# Access H2 console (if enabled in future)
jdbc:h2:file:./camunda-h2-database
```

## Architecture

### Process Domain Organization

The codebase is organized by **workflow domains** under `com.konnectxd.workflow.process`:

```
process/
├── three_d/         # 3D design workflow processes
├── pid/             # PID engineering processes
├── supplychain/     # Material procurement processes
└── construction/    # Construction/installation processes
```

### Component Types by Function

Each domain contains organized subdirectories by Camunda component type:

- **`impact_analyzer/`**: JavaDelegate implementations for analyzing change impacts (e.g., `PIDChangeImpactAnalys`, `ThreeDChangeImpactAnalys`)
- **`signal_event/in/`**: ExecutionListener implementations for incoming signal events (e.g., `FirstPIDReleaseRevision`)
- **`signal_event/out/`**: JavaDelegate implementations for outgoing signal events (e.g., `FirstReleaseRevision`)
- **`message_event/out/`**: JavaDelegate implementations for sending messages between processes (e.g., `SendOrderMaterialRequisition`, `MaterialAllocatedEvent`)

### Inter-Process Communication Pattern

The system uses Camunda's **message correlation** to start and communicate between process instances:

```java
// Example from SendOrderMaterialRequisition.java:18-26
ProcessInstance startedProcessInstance = runtimeService
    .createMessageCorrelation("Message_Material_Allocated")
    .processInstanceBusinessKey(delegateExecution.getBusinessKey())
    .setVariable("orderId", orderId)
    .correlateStartMessage();
```

Key points:
- Message events trigger process instances in other domains
- **Business keys** (e.g., PID number, ISO number) are used to correlate related process instances
- Process variables carry data between workflows (e.g., `lineNumberChanged`, `isoNumberChanged`, `orderId`)

### Decision Management

The system uses **DMN (Decision Model and Notation)** for business rules:

```java
// Example from SpoolImpactAnalysService.java:42
DmnDecisionTableResult result = decisionService.evaluateDecisionTableByKey(
    "Decision_SpoolEvaluationTable",
    decisionInput
);
```

DMN tables evaluate conditions (like spool status) and return decisions.

### BPMN Process Definitions

- BPMN files are stored in `src/main/resources/` with `.bpmn` extension
- Processes are auto-deployed on application startup (via `META-INF/processes.xml` configuration)
- Process IDs in BPMN (e.g., `impact-analyzer-process`) are referenced when starting instances

## Adding New Workflow Components

### When adding a JavaDelegate for service tasks:
1. Implement `org.camunda.bpm.engine.delegate.JavaDelegate`
2. Override `execute(DelegateExecution delegateExecution)`
3. Use `@Slf4j` annotation for logging
4. Place in appropriate domain subdirectory by function type
5. Reference in BPMN using fully qualified class name

### When adding an ExecutionListener for signal events:
1. Implement `org.camunda.bpm.engine.delegate.ExecutionListener`
2. Override `notify(DelegateExecution delegateExecution)`
3. Typically used to set business keys from process variables
4. Place in `signal_event/in/` subdirectory

### When adding message correlation logic:
1. Get ProcessEngine: `ProcessEngines.getDefaultProcessEngine()`
2. Use RuntimeService to create message correlation
3. Always set business key for traceability
4. Pass required variables using `.setVariable()`

## Important Patterns

### Business Key Management
Process business keys are critical for tracking related workflows. They are typically set in signal event listeners:
```java
// From FirstPIDReleaseRevision.java:15-16
String businessKey = delegateExecution.getVariable("pidNumber").toString();
delegateExecution.setProcessBusinessKey(businessKey);
```

### Logging Standards
All components use SLF4J logging with the `@Slf4j` annotation. Always log:
- Business keys on process triggers
- Key variables being processed
- Important state transitions

### External API Integration
Impact analyzers are designed to call external Python APIs for change impact analysis (see comments in `ThreeDChangeImpactAnalys.java:15`).

## Database Schema
Camunda BPM manages its own schema automatically in the H2 database. Process data, history, and runtime information are stored in Camunda's tables.
