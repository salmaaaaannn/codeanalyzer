# CodeGuard 🛡️
### *GitHub Repository-Based Automated Source Code Analysis, Testing & Quality Improvement System*

> **"Write Better Code. Find Bugs Earlier. Build Reliable Software."**

---

## 📌 Academic Project Profile
* **Project Title:** CodeGuard — GitHub Repository-Based Automated Source Code Analysis, Testing and Quality Improvement System
* **Project Type:** Advanced Core Java Desktop Application / Academic Project
* **Language:** Java 17+
* **User Interface:** Java Swing (FlatLaf / Modern UI with SwingWorker background execution)
* **Database & Persistence:** MySQL 8+ via JDBC
* **Build Tool:** Apache Maven
* **Key Java Concepts:** Object-Oriented Programming (OOP), Inheritance, Abstraction, Polymorphism, Method Overloading/Overriding, Custom Exception Handling, Collections Framework, Generics, Java Streams, File Handling, Multithreading & `ExecutorService`, Concurrency & Thread-Safety, JDBC Transactions, Swing GUI programming.

---

## 📑 Table of Contents
1. [Project Overview & Goals](#1-project-overview--goals)
2. [Key Features](#2-key-features)
   - [2.1 GitHub Repository Management](#21-github-repository-management)
   - [2.2 Bug Detection & Static Analysis](#22-bug-detection--static-analysis)
   - [2.3 Code Quality & Smell Detection](#23-code-quality--smell-detection)
   - [2.4 Automated Code Cleaning & Fix Validation](#24-automated-code-cleaning--fix-validation)
   - [2.5 Security Vulnerability Analysis](#25-security-vulnerability-analysis)
   - [2.6 Dependency Vulnerability Scanning](#26-dependency-vulnerability-scanning)
   - [2.7 Black Box Testing](#27-black-box-testing)
   - [2.8 White Box Testing & Coverage](#28-white-box-testing--coverage)
   - [2.9 Cross-Module & Architecture Analysis](#29-cross-module--architecture-analysis)
   - [2.10 API & Database Query Inspection](#210-api--database-query-inspection)
   - [2.11 AI-Powered Code Intelligence – Gemini & OpenAI Integration](#211-ai-powered-code-intelligence--gemini--openai-integration)
   - [2.12 Dashboard, History & Reports](#212-dashboard-history--reports)
   - [2.13 Indicative Code Quality Score](#213-indicative-code-quality-score)
3. [How It Works (System Workflow)](#3-how-it-works-system-workflow)
4. [Technology Stack](#4-technology-stack)
5. [System Architecture](#5-system-architecture)
6. [Folder & Project Structure](#6-folder--project-structure)
7. [Testing Strategy](#7-testing-strategy)
8. [Code Cleaning & Fix Validation Workflow](#8-code-cleaning--fix-validation-workflow)
9. [Large Repository Support & Performance](#9-large-repository-support--performance)
10. [Database Design & ER Schema](#10-database-design--er-schema)
11. [Setup & Installation](#11-setup--installation)
12. [Development Roadmap](#12-development-roadmap)
13. [Core Java Concepts Demonstrated](#13-core-java-concepts-demonstrated)
14. [Security & Safe Execution Guidelines](#14-security--safe-execution-guidelines)
15. [Limitations](#15-limitations)
16. [Future Enhancements](#16-future-enhancements)
17. [Phase 1 Foundation – Implementation & Verification Status](#17-phase-1-foundation--implementation--verification-status)
18. [Phase 2 – GitHub Repository Management & Integration Status](#18-phase-2--github-repository-management--integration-status)
19. [Phase 3 – Static Code Analysis, Bug Detection & AI Integration Status](#19-phase-3--static-code-analysis-bug-detection--ai-integration-status)

---

## 1. Project Overview & Goals

**CodeGuard** is an advanced Java desktop application engineered to ingest GitHub repositories from a supplied URL, inspect project files, and detect potential runtime bugs, code smells, duplicate blocks, security vulnerabilities, and testing gaps.

Users submit a repository URL, select a target branch or specific commit hash, and receive structured findings featuring file paths, line numbers, severity tags, root-cause explanations, and actionable recommendations.

### Primary Objectives
- **Automated Repository Retrieval:** Validate and clone public GitHub repositories to isolated workspace directories using Git/JGit.
- **Deep Code Analysis:** Parse Java Abstract Syntax Trees (AST) using JavaParser and combine static rules (PMD, SpotBugs) to discover bugs and design antipatterns without compiling or executing arbitrary untrusted code.
- **Security & Dependency Auditing:** Search source code for hardcoded secrets, injection vectors, and weak cryptographic configurations, and scan dependencies (`pom.xml`, Gradle) against OWASP and OSV vulnerability databases.
- **Dual Testing Engine:**
  - **Black Box Testing:** Execute test suites, generate boundary value and equivalence partition test scenarios for supported methods, and record pass/fail statuses.
  - **White Box Testing:** Measure line, branch, instruction, and method coverage through JaCoCo instrumentation.
- **Safe Code Cleaning & Remediation:** Offer automated code refactoring, side-by-side diff reviews, and sandbox validation where fixes are applied to isolated working copies and verified by re-running tests.
- **Comprehensive Reporting & Persistence:** Store scan histories, findings, and test metrics in MySQL via JDBC, offering interactive dashboards and PDF/CSV export capabilities.
- **Academic Rigor:** Serve as a showcase of Core Java, Object-Oriented Design, Concurrency, Design Patterns, and Swing desktop engineering.

---

## 2. Key Features

### 2.1 GitHub Repository Management
- Validate remote repository URLs (HTTPS/SSH format verification).
- Clone public repositories into a sandboxed `workspace/repositories/` folder using JGit or local Git.
- Branch and commit picker: list available branches and recent commits.
- Display repository metadata (commit hash, branch name, total files, directory hierarchy).
- Automatic detection of build systems (Maven `pom.xml`, Gradle `build.gradle` / `build.gradle.kts`) and source folder layouts (`src/main/java`, `src/test/java`).
- Exclusion filters for irrelevant/generated directories (`.git`, `target/`, `build/`, `.idea/`, `node_modules/`).
- Commit comparison: view evolution of issues and quality scores across revisions.

### 2.2 Bug Detection & Static Analysis
Custom AST visitors (JavaParser) coupled with PMD and SpotBugs rules identify common runtime pitfalls:
- Null-pointer dereference risks and unvalidated method returns.
- Array index out-of-bounds risks.
- Division-by-zero vulnerabilities in arithmetic expressions.
- Empty or swallow-all `catch` blocks.
- Dead, unreachable, or redundant code branches.
- Unclosed resource leaks (streams, sockets, JDBC connections not leveraging `try-with-resources`).
- Suspicious assignments (e.g., self-assignment, assignment within `if` conditions).
- Poor exception handling (catching generic `Throwable`, throwing raw `Exception`).
- Infinite loop conditions (missing or constant loop termination predicates).
- Risky type casts and widening/narrowing conversion errors.

> **Note:** Static analysis indicates potential risk patterns; runtime manifestation depends on dynamic control flow.

### 2.3 Code Quality & Smell Detection
- **Code Duplication:** PMD CPD (Copy/Paste Detector) to isolate duplicated logic across classes.
- **Class & Method Metrics:** Long Method detection (> 50 lines), Large Class detection (> 500 lines).
- **Cyclomatic Complexity:** Measurement of control flow complexity per method (flagging McCabe complexity > 10).
- **Deep Nesting:** Identify statements nested > 4 levels deep.
- **Naming Standards:** Check compliance with standard Java conventions (camelCase, PascalCase, UPPER_SNAKE_CASE).
- **Excessive Parameters:** Flag methods accepting > 5 parameters (recommending parameter objects).
- **Maintainability Index & Technical Debt Estimates:** Estimate remediation hours based on issue count and severity.

### 2.4 Automated Code Cleaning & Fix Validation
- Safe removal of unused imports and variables.
- Standardized code formatting using Google Java Format.
- Simplification of redundant boolean expressions and ternary operators.
- Safe extraction suggestions for duplicated statements.
- **Side-by-Side Diff Viewer:** Interactive GUI component comparing original and transformed code with highlighted insertions/deletions.
- **Strict Safeguard:** Original repository files remain untouched until explicitly approved. Fixes are tested on an isolated working copy; if tests fail or new bugs emerge, changes are rejected.

### 2.5 Security Vulnerability Analysis
- **Secret & Credential Detection:** Regex and entropy-based identification of hardcoded passwords, AWS access keys, JWT tokens, private keys, and API tokens.
- **Injection Flaws:** SQL injection patterns (dynamic string concatenation in JDBC/JPA queries), command injection, and LDAP injection risks.
- **Unsafe Deserialization:** Insecure usage of `ObjectInputStream.readObject()` without type filtering.
- **Path Traversal:** File system access using unvalidated user inputs (`../` sequences).
- **Cryptographic Weaknesses:** Detection of deprecated algorithms (MD5, SHA-1, DES, ECB cipher mode, weak PRNG instances like `java.util.Random` instead of `SecureRandom`).

### 2.6 Dependency Vulnerability Scanning
- Parse dependency descriptors (`pom.xml`, `build.gradle`).
- Extract direct and transitive dependency coordinates (`groupId`, `artifactId`, `version`).
- Match dependencies against the **OSV (Open Source Vulnerabilities) API** and **OWASP Dependency-Check**.
- Present CVE identifiers, CVSS severity scores, vulnerable version ranges, and recommended fixed versions.

### 2.7 Black Box Testing
Focuses on evaluating external software behavior without inspecting internal bytecode:
- Automatic discovery and execution of existing JUnit 4 and JUnit 5 test cases.
- Method signature analysis to generate candidate test vectors (Positive, Negative, Boundary Value Analysis, and Equivalence Partitioning).
- Generating corner cases: `null`, empty string `""`, max/min integer values, negative numbers, extreme floats.
- Executing generated test cases against user-defined or contract-specified expected values.
- Logging test metrics: pass count, failure count, execution duration, and error traces.

### 2.8 White Box Testing & Coverage
Examines internal control flow and structural test effectiveness:
- JaCoCo instrumentation integrated with the project test runner.
- Comprehensive coverage indicators:
  - **Line Coverage** (percentage of executable source lines reached).
  - **Instruction Coverage** (Java bytecode instructions evaluated).
  - **Branch Coverage** (boolean branches evaluated in `if`, `switch`, `while`).
  - **Method & Class Coverage** (proportions invoked).
- Visual highlighting of uncovered lines directly in the code viewer.
- Historical coverage tracking across scans.

### 2.9 Cross-Module & Architecture Analysis
- Module and package dependency mapping.
- Class-to-class dependency matrix and coupling metrics (Afferent/Efferent coupling).
- Cyclic dependency detection between packages.
- Controller-Service-Repository architectural layer compliance checks.

### 2.10 API & Database Query Inspection
- Automatic detection of Spring Web / JAX-RS REST endpoints (`@GetMapping`, `@PostMapping`, `@RequestMapping`).
- Validation check: identify unvalidated request bodies (missing `@Valid`, `@NotNull`).
- Raw SQL string construction vs parameterized queries in DAO/Repository layers.

### 2.11 AI-Powered Code Intelligence – Gemini & OpenAI Integration

CodeGuard integrates AI capabilities across its major modules using the **Google Gemini API and OpenAI API**. The AI engine acts as an intelligent assistant that helps analyze source code, detect potential problems, improve code quality, generate test cases, recommend fixes, and explain technical issues.

Instead of limiting AI to a chatbot, CodeGuard uses a centralized AI service that communicates with different modules throughout the application.

#### 1. AI Integration Across All Modules

| Module | AI-Powered Capabilities |
|---|---|
| **Bug Detection** | Explain detected bugs, identify possible causes, and recommend solutions. |
| **Code Cleaning** | Suggest cleaner, more readable, optimized Java code. |
| **Code Refactoring** | Recommend method extraction, class restructuring, and improved design patterns. |
| **Code Quality** | Identify code smells, complex methods, poor naming, and maintainability issues. |
| **Security Analysis** | Explain potential vulnerabilities and recommend secure coding practices. |
| **Black Box Testing** | Generate JUnit test cases, positive and negative scenarios, and boundary-value inputs. |
| **White Box Testing** | Analyze coverage reports and suggest tests for uncovered branches and methods. |
| **Duplicate Code Detection** | Explain duplicated code and suggest opportunities for code reuse. |
| **Dependency Analysis** | Explain dependency vulnerabilities and recommend safer dependency versions when supported by advisory data. |
| **Code Review** | Review Java classes and methods and provide improvement recommendations. |
| **Error Analysis** | Explain compilation errors, exceptions, and failed test results. |
| **Documentation** | Generate JavaDoc comments, method descriptions, and technical documentation. |

#### 2. Centralized AI Architecture

All AI requests pass through one centralized service instead of implementing separate API integrations in every module.

```text
src/main/java/com/codeguard/ai/
├── AIService.java            # Central service for sending requests and receiving responses
├── AIProvider.java           # Common interface for different AI providers
├── GeminiProvider.java       # Handles Google Gemini API communication
├── OpenAIProvider.java       # Handles OpenAI API communication
├── AIConfig.java             # Manages provider selection, model configuration, and API settings
├── AIResponse.java           # Standardizes AI responses
├── AICodeAnalyzer.java       # Explains source-code issues
├── AITestGenerator.java      # Generates candidate test cases
├── AICodeCleaner.java        # Recommends code-cleaning improvements
├── AIFixSuggester.java       # Suggests corrections for detected problems
├── AISecurityAssistant.java  # Explains security findings
├── AICodeReviewer.java       # Provides AI-assisted code reviews
└── AIPromptManager.java      # Maintains reusable prompts for each analysis task
```

#### 3. AI-Assisted Testing Workflow

AI helps improve both Black Box and White Box Testing:

* **Black Box Testing:**
  - Generate candidate JUnit 5 test methods.
  - Suggest valid and invalid input combinations.
  - Generate boundary-value test scenarios.
  - Suggest null, empty, negative, and extreme input cases where applicable.
  - Analyze failed test cases and recommend additional test scenarios.

* **White Box Testing:**
  - Analyze JaCoCo coverage reports.
  - Identify methods and branches with insufficient coverage.
  - Recommend test cases for uncovered code.
  - Explain why particular execution paths may not have been tested.
  - Suggest improvements to the existing test suite.

* **Testing Validation:**
  AI-generated test cases must be reviewed before execution. JUnit 5 executes approved tests, and JaCoCo measures actual coverage. AI-generated tests must never be considered passed until they have actually executed successfully.

#### 4. AI-Assisted Code Cleaning and Fixes

CodeGuard uses AI to recommend code improvements:
- Suggest cleaner Java implementations.
- Recommend removing redundant code.
- Suggest simpler conditional statements.
- Recommend improved exception handling.
- Suggest resource management using `try-with-resources`.
- Recommend method extraction and refactoring.
- Explain the benefits and risks of proposed changes.
- Display original and suggested code side by side.

**Fix Validation Workflow:**
1. Detect a potential issue.
2. Send the relevant source-code context to the configured AI provider.
3. Receive an explanation and proposed correction.
4. Display the original and suggested code.
5. Allow the user to approve or reject the suggestion.
6. Apply approved changes to a separate working copy.
7. Re-run static analysis and relevant tests.
8. Display validation results before the user decides whether to keep the change.

> **Crucial Rule:** AI must never automatically overwrite the original repository.

#### 5. AI Provider Configuration

CodeGuard supports two AI providers:
- **Google Gemini API**
- **OpenAI API**

Users configure their preferred provider and supported model:
- Provider selection (`GEMINI` or `OPENAI`).
- API key configuration.
- Model selection (e.g. `gemini-1.5-pro`, `gpt-4o`).
- Connection testing.
- Request timeout handling.
- Error handling and retry limits.
- Token and usage monitoring where available.

API keys must be stored securely outside the source code. Never commit API keys to GitHub or expose them in application logs.

Example environment variables:
```properties
GEMINI_API_KEY=your_gemini_api_key
OPENAI_API_KEY=your_openai_api_key
AI_PROVIDER=GEMINI
AI_MODEL=your_supported_model
```

#### 6. AI Safety and Validation

AI recommendations are advisory and may contain incorrect or incomplete information. CodeGuard enforces:
- Validate AI-generated code before applying changes.
- Run relevant tests after approved modifications.
- Never treat AI explanations as proof that a vulnerability exists or has been fixed.
- Keep the original repository unchanged.
- Require user approval before applying AI-generated modifications.
- Send only the necessary source-code context to the provider.
- Obtain user authorization before sending private repository code to an external AI service.
- Handle API failures gracefully without interrupting core application workflows.
- Clearly distinguish AI recommendations from verified analyzer and testing results.

#### 7. API Key Requirement Matrix

| Feature | API Key Required |
|---|:---:|
| AI Bug Explanation | **Yes** |
| AI Code Cleaning Suggestions | **Yes** |
| AI Refactoring Suggestions | **Yes** |
| AI Security Explanations | **Yes** |
| AI Test Case Generation | **Yes** |
| AI Coverage Recommendations | **Yes** |
| AI Code Review | **Yes** |
| AI Documentation Generation | **Yes** |
| JavaParser Static Analysis | **No** |
| PMD / SpotBugs Analysis | **No** |
| JUnit Test Execution | **No** |
| JaCoCo Coverage | **No** |
| Google Java Format | **No** |
| MySQL Database Operations | **No** |

**Important:** CodeGuard's core functionality continues working completely offline even when no AI API key is configured. AI-powered features are activated dynamically when valid provider credentials are provided.

#### 8. Expected Outcome

With AI integration, CodeGuard becomes an AI-assisted Java repository analysis and testing platform combining traditional static analysis, automated testing, security scanning, and code quality tools with intelligent explanations, test generation, code improvement recommendations, and AI-assisted reviews.

> **AI Integration Goal:**
> *"Detect issues, understand problems, generate tests, recommend improvements, and validate code changes — all within one application."*


### 2.12 Dashboard, History & Reports
- **Dashboard:** Interactive cards with total files, bug count, security warnings, code smell count, test pass rate, and quality score.
- **Filtering & Search:** Real-time filtering by severity (Critical, Major, Minor, Info), category, file path, and rule ID.
- **Exporting:**
  - **PDF Reports:** Clean, structured summary documents with tables and metrics.
  - **CSV Reports:** Flat tabular data for further spreadsheet processing.
- **History Tracking:** Browse previous scans for any repository, compare trends, and review fixes applied.

### 2.13 Indicative Code Quality Score
An aggregated score (0 to 100) computed using normalized category benchmarks:

$$\text{Quality Score} = (0.30 \times S_{\text{Bug}}) + (0.25 \times S_{\text{Quality}}) + (0.25 \times S_{\text{Security}}) + (0.20 \times S_{\text{Coverage}})$$

| Category | Weight | Description |
| :--- | :---: | :--- |
| **Bug Analysis** | 30% | Frequency and severity of potential runtime bugs |
| **Code Quality** | 25% | Duplication, complexity, smells, naming standards |
| **Security Analysis** | 25% | Hardcoded credentials, injection vulnerabilities, CVEs |
| **Test Coverage** | 20% | JaCoCo line and branch coverage percentage |
| **Total** | **100%** | Comprehensive quality rating |

---

## 3. How It Works (System Workflow)

```mermaid
flowchart TD
    A([User Signs In / Registers]) --> B[Submit GitHub Repository URL]
    B --> C[Select Branch or Commit Hash]
    C --> D[Git/JGit Clones into Isolated Workspace]
    D --> E[Inspect Project Structure & Dependencies]
    
    subgraph AnalysisEngine [Concurrent Analysis Engine]
        E --> F1[JavaParser AST Bug Detection]
        E --> F2[PMD & SpotBugs Static Analysis]
        E --> F3[PMD CPD Code Duplication]
        E --> F4[Security & Secret Scanner]
        E --> F5[Dependency Vulnerability Scanner - OSV/OWASP]
    end

    AnalysisEngine --> G{User Authorized Test Execution?}
    G -- Yes --> H[Execute Black Box Tests & JaCoCo Coverage]
    G -- No --> I[Skip Dynamic Testing Phase]
    H --> J[Calculate Normalized Quality Score]
    I --> J
    
    J --> K[Display Results on Swing Dashboard]
    K --> L[Generate Clean Code Suggestions]
    
    subgraph FixValidation [Fix & Validation Cycle]
        L --> M[Side-by-Side Diff Viewer]
        M --> N{Approve Fix?}
        N -- Yes --> O[Apply to Isolated Working Copy]
        O --> P[Re-run Tests & Re-analyze Working Copy]
        P --> Q{Validation Passed?}
        Q -- Yes --> R[Merge Fix into Repository Copy]
        Q -- No --> S[Rollback Changes & Notify User]
        N -- No --> T[Discard Suggestion]
    end
    
    K --> U[Save Scan to MySQL & Export PDF/CSV Reports]
```

---

## 4. Technology Stack

| Layer / Role | Technology | Specific Purpose |
| :--- | :--- | :--- |
| **Programming Language** | Java 17+ (LTS) | Modern Java features (Records, Sealed Classes, Pattern Matching, Streams) |
| **GUI Framework** | Java Swing + FlatLaf | Clean, modern desktop graphical user interface with light/dark theme |
| **Concurrency** | `ExecutorService`, `SwingWorker` | Non-blocking UI operations and multi-threaded file scanning |
| **Database** | MySQL 8.0+ | Relational persistence for users, scans, findings, test cases, and fixes |
| **Database Access** | JDBC (PreparedStatements) | Robust SQL execution, transaction management, and connection pooling |
| **Build & Dependencies** | Apache Maven | Build lifecycle, dependency management, and build plugins |
| **Git Operations** | JGit / Git CLI | Programmatic repository cloning, branch switching, and diff retrieval |
| **AST Parser** | JavaParser (3.25+) | Abstract Syntax Tree traversal, visitor pattern, and source transformations |
| **Static Analyzers** | PMD 7+ & SpotBugs | Bytecode inspection, bug pattern recognition, and rule sets |
| **Duplication Scanner**| PMD CPD | Copy/Paste Detector across multi-file Java packages |
| **Formatter** | Google Java Format | Standardized automated code beautification |
| **Refactoring** | OpenRewrite / JavaParser | Semantic recipe execution and automated AST refactoring |
| **Test Framework** | JUnit 5 (Jupiter Engine) | Dynamic execution of unit tests and programmatic result capture |
| **Coverage Engine** | JaCoCo | Bytecode instrumentation for line, instruction, and branch coverage |
| **Dependency Auditing**| OWASP Dependency-Check / OSV API | Querying public CVE databases for known library vulnerabilities |
| **Reporting** | OpenPDF / iText & OpenCSV | Document generation for PDF and CSV export |
| **Security Utilities** | BCrypt / PBKDF2 | Salting and hashing user credentials securely |
| **Optional AI Assistant**| Google Gemini / OpenAI REST API | Contextual explanations and intelligent refactoring proposals |

---

## 5. System Architecture

```
                                  +-----------------------+
                                  |     JAVA SWING UI     |
                                  | (Dashboard, DiffView) |
                                  +-----------+-----------+
                                              |
                                              v
                                  +-----------------------+
                                  |      CONTROLLERS      |
                                  | (Login, Analysis, UI) |
                                  +-----------+-----------+
                                              |
                     +------------------------+------------------------+
                     |                                                 |
                     v                                                 v
        +-------------------------+                       +-------------------------+
        |     SERVICE LAYER       |                       |   GIT REPO MANAGER      |
        | (Orchestrates Analysis) |                       | (JGit / Workspace Cloner)|
        +------------+------------+                       +------------+------------+
                     |                                                 |
                     v                                                 v
        +-------------------------+                       +-------------------------+
        |     ANALYSIS ENGINE     |                       |  LOCAL WORKSPACE STORAGE|
        |   (Concurrent Workers)  |                       |  (repos, diff copies)   |
        +------------+------------+                       +-------------------------+
                     |
     +---------------+---------------+---------------+
     |                               |               |
     v                               v               v
+------------------+       +------------------+  +------------------+
|   BUG DETECTOR   |       |   CODE QUALITY   |  |     SECURITY     |
| (JavaParser,     |       | (Complexity, CPD,|  | (Secrets, SQLi,  |
|  SpotBugs rules) |       |  Code Smells)    |  |  OSV / OWASP)    |
+--------+---------+       +--------+---------+  +--------+---------+
         |                          |                     |
         +-----------------+--------+---------------------+
                           |
                           v
              +-------------------------+
              |       TEST ENGINE       |
              | +---------------------+ |
              | | Black Box (JUnit 5) | |
              | | White Box (JaCoCo)  | |
              | +---------------------+ |
              +------------+------------+
                           |
                           v
              +-------------------------+
              |      CLEANER & DIFF     |
              | (Format, Rewrite, Test) |
              +------------+------------+
                           |
                           v
              +-------------------------+
              |    PERSISTENCE & DAO    |
              |  +--------------------+ |
              |  | JDBC Transactions  | |
              |  | MySQL 8 Database   | |
              |  +--------------------+ |
              +------------+------------+
                           |
                           v
              +-------------------------+
              |     REPORTS & AI        |
              | (PDF/CSV, Gemini Assist)|
              +-------------------------+
```

### Component Responsibilities
- **UI Layer (`com.codeguard.ui`):** Renders views, handles user inputs, and delegates to background workers (`SwingWorker`).
- **Controller Layer (`com.codeguard.controller`):** Coordinates user gestures, validates input states, and triggers background services.
- **Service Layer (`com.codeguard.service`):** High-level workflow orchestration (cloning -> parsing -> analyzing -> scoring -> persisting).
- **Git Manager (`com.codeguard.github`):** Clones repositories, checks out refs, isolates folders, and computes working copy diffs.
- **Analyzer Engine (`com.codeguard.analyzer`):** Uses JavaParser visitors and static analysis rules to extract structural code findings.
- **Security Engine (`com.codeguard.security`):** Inspects syntax nodes for secret patterns, injection paths, and runs dependency vulnerability checks.
- **Testing Engine (`com.codeguard.testing`):** Programmatically triggers JUnit test runners, generates edge-case vectors, and collects JaCoCo coverage dumps.
- **Cleaner Engine (`com.codeguard.cleaner`):** Generates automated refactorings, renders visual diffs, and validates fixes on disposable sandbox branches.
- **DAO Layer (`com.codeguard.dao`):** Implements Data Access Objects using JDBC `PreparedStatement` to ensure reliable database persistence.
- **Utilities (`com.codeguard.util`):** Cross-cutting concerns including secure password hashing (BCrypt), file traversal, and system configuration.

---

## 6. Folder & Project Structure

```text
CodeGuard/
|-- pom.xml                               # Root Maven project descriptor
|-- README.md                             # Comprehensive project documentation
|-- database.sql                          # MySQL database initialization script
|-- .gitignore                            # Version control exclusion rules
|
|-- workspace/                            # Isolated working area (git-ignored)
|   `-- repositories/                     # Cloned target repositories
|
|-- reports/                              # Output directory for exported reports
|   |-- pdf/                              # Generated PDF summaries
|   `-- csv/                              # Exported CSV data
|
|-- src/
|   |-- main/
|   |   |-- java/
|   |   |   `-- com/codeguard/
|   |   |       |-- Main.java             # Desktop application entry point
|   |   |       |
|   |   |       |-- config/               # Database & application configurations
|   |   |       |   `-- DBConnection.java # Thread-safe JDBC connection manager
|   |   |       |
|   |   |       |-- model/                # Data domain entities
|   |   |       |   |-- User.java
|   |   |       |   |-- Repository.java
|   |   |       |   |-- CodeIssue.java
|   |   |       |   |-- AnalysisReport.java
|   |   |       |   |-- TestCase.java
|   |   |       |   `-- CodeFix.java
|   |   |       |
|   |   |       |-- controller/           # Event handlers and UI mediators
|   |   |       |   |-- LoginController.java
|   |   |       |   `-- AnalysisController.java
|   |   |       |
|   |   |       |-- ui/                   # Java Swing views and custom components
|   |   |       |   |-- LoginFrame.java
|   |   |       |   |-- DashboardFrame.java
|   |   |       |   |-- RepositoryFrame.java
|   |   |       |   |-- AnalysisFrame.java
|   |   |       |   |-- TestingFrame.java
|   |   |       |   |-- CodeReviewFrame.java
|   |   |       |   `-- ReportFrame.java
|   |   |       |
|   |   |       |-- github/               # Git / JGit integration
|   |   |       |   `-- GitRepositoryManager.java
|   |   |       |
|   |   |       |-- analyzer/             # AST & code quality analysis engine
|   |   |       |   |-- CodeAnalyzer.java
|   |   |       |   |-- JavaParserAnalyzer.java
|   |   |       |   |-- BugDetector.java
|   |   |       |   |-- CodeSmellDetector.java
|   |   |       |   |-- DuplicateDetector.java
|   |   |       |   `-- ComplexityAnalyzer.java
|   |   |       |
|   |   |       |-- security/             # Security and vulnerability detection
|   |   |       |   |-- SecurityAnalyzer.java
|   |   |       |   `-- DependencyScanner.java
|   |   |       |
|   |   |       |-- testing/              # Black Box & White Box test automation
|   |   |       |   |-- BlackBoxTester.java
|   |   |       |   |-- WhiteBoxTester.java
|   |   |       |   |-- TestCaseGenerator.java
|   |   |       |   `-- CoverageAnalyzer.java
|   |   |       |
|   |   |       |-- cleaner/              # Refactoring and fix validation
|   |   |       |   |-- CodeCleaner.java
|   |   |       |   |-- RefactoringService.java
|   |   |       |   `-- CodeDiffViewer.java
|   |   |       |
|   |   |       |-- service/              # Core business services
|   |   |       |   |-- AnalysisService.java
|   |   |       |   |-- RepositoryService.java
|   |   |       |   `-- ReportService.java
|   |   |       |
|   |   |       |-- dao/                  # JDBC Data Access Objects
|   |   |       |   |-- UserDAO.java
|   |   |       |   |-- RepositoryDAO.java
|   |   |       |   |-- IssueDAO.java
|   |   |       |   `-- ReportDAO.java
|   |   |       |
|   |   |       |-- exception/            # Custom application exceptions
|   |   |       |   `-- AnalysisException.java
|   |   |       |
|   |   |       |-- util/                 # Utility helpers
|   |   |       |   |-- PasswordUtil.java
|   |   |       |   `-- FileUtil.java
|   |   |       |
|   |   |       `-- ai/                   # Optional AI assistant integration
|   |   |           `-- AICodeAssistant.java
|   |   |
|   |   `-- resources/
|   |       |-- application.properties.example
|   |       `-- icons/
|   |
|   `-- test/
|       `-- java/
|           `-- com/codeguard/            # Unit tests for CodeGuard components
|
`-- docs/
    |-- architecture.md                   # Architectural blueprints
    |-- database-design.md                # Schema details & data dictionary
    `-- testing-strategy.md               # Detailed QA and verification strategy
```

---

## 7. Testing Strategy

### Black Box Testing
1. **Discovery:** Scans repository test paths (`src/test/java`) and discovers existing test suites using reflection / JUnit launcher.
2. **Signature Inspection:** Parses public service/utility methods to identify parameter types (integers, strings, booleans, arrays).
3. **Scenario Generation:** Automatically synthesizes test matrices using:
   - **Boundary Value Analysis (BVA):** Evaluates extremes (e.g., for integers: `MIN_VALUE`, `-1`, `0`, `1`, `MAX_VALUE`).
   - **Equivalence Partitioning (EP):** Partitions valid inputs, invalid types, null instances, and empty strings.
4. **Execution:** Runs tests via `org.junit.platform.launcher.Launcher` and compares observed returns against pre-configured assertions or invariants.
5. **Reporting:** Records execution time, status (`PASS`, `FAIL`, `SKIPPED`, `ERROR`), and stack traces.

### White Box Testing
1. **Build Preparation:** Verifies presence of a valid Maven/Gradle build script.
2. **JaCoCo Instrumentation:** Attaches JaCoCo Java agent dynamically or triggers `mvn jacoco:report`.
3. **Test Execution:** Executes the test suites under coverage measurement.
4. **Data Aggregation:** Parses the resulting binary `jacoco.exec` or XML report.
5. **Coverage Metrics Extraction:**
   - Evaluates line, instruction, branch, method, and class coverage.
   - Highlights uncovered lines directly in CodeGuard's code viewer pane.
   - Warns when branch coverage is low despite high line coverage.

---

## 8. Code Cleaning & Fix Validation Workflow

```
+-------------------------------------------------------------------------+
|                         DETECTED ISSUE SELECTED                         |
|               (e.g., Unclosed FileInputStream on Line 42)               |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                  GENERATE PROPOSED REFACTORING / PATCH                  |
|          (Transform to try-with-resources statement via AST)             |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                       SIDE-BY-SIDE DIFF VIEWER                          |
|         Original Code (Red)        |       Proposed Patch (Green)       |
+------------------------------------+------------------------------------+
                                     |
               +---------------------+---------------------+
               |                                           |
               v                                           v
     [ USER REJECTS ]                            [ USER APPROVES ]
               |                                           |
               v                                           v
       Discard Patch                       Create Isolated Working Copy
                                           Apply Patch to Working Copy
                                                           |
                                                           v
                                            Run Test Suite on Working Copy
                                                           |
                                    +----------------------+----------------------+
                                    |                                             |
                              [ TESTS PASS ]                                [ TESTS FAIL ]
                                    |                                             |
                                    v                                             v
                           Validate & Merge                             Rollback Working Copy
                           Update Quality Score                         Display Failure Logs
```

---

## 9. Large Repository Support & Performance

CodeGuard accommodates medium-to-large multi-module enterprise codebases (such as e-commerce, banking, ERP systems) by applying resilient processing patterns:

1. **Controlled Cloning:** Shallow clones (`--depth 1`) or specific branch clones to conserve disk and network overhead.
2. **Directory Filtering:** Skips binary artifacts, generated classes, node modules, and test fixtures (`target/`, `build/`, `.git/`, `.gradle/`, `.m2/`).
3. **Multi-Threaded Analysis:** Employs a managed `ExecutorService` thread pool sized according to available CPU cores (`Runtime.getRuntime().availableProcessors()`).
4. **Incremental & File-Chunk Scanning:** Processes individual `.java` files asynchronously and writes intermediate findings to MySQL, preventing high heap consumption.
5. **Configurable Execution Limits:**
   - Maximum repository size cap (e.g., 500 MB).
   - Maximum file count limit (e.g., 5,000 files).
   - Analysis timeout thresholds per file (e.g., 10 seconds per AST parse).
6. **Cancellation & Progress Monitoring:** Thread-safe cancellation handles allow the user to pause or abort scans cleanly from the Swing UI.

---

## 10. Database Design & ER Schema

Database Name: `codeguard_db`

```mermaid
erDiagram
    USERS ||--o{ REPOSITORIES : owns
    REPOSITORIES ||--o{ SCANS : undergoes
    SCANS ||--o{ ISSUES : identifies
    SCANS ||--o{ TEST_CASES : records
    SCANS ||--o{ COVERAGE_REPORTS : measures
    ISSUES ||--o{ CODE_FIXES : receives

    USERS {
        int user_id PK
        string username
        string email UK
        string password_hash
        datetime created_at
    }

    REPOSITORIES {
        int repository_id PK
        int user_id FK
        string repository_name
        string repository_url
        string branch_name
        string commit_hash
        datetime created_at
    }

    SCANS {
        int scan_id PK
        int repository_id FK
        string scan_status
        int total_files
        decimal quality_score
        datetime started_at
        datetime completed_at
    }

    ISSUES {
        int issue_id PK
        int scan_id FK
        string file_path
        int line_number
        string rule_id
        string issue_type
        string severity
        text description
        text recommendation
    }

    TEST_CASES {
        int test_id PK
        int scan_id FK
        string test_type
        string test_name
        text expected_result
        text actual_result
        string test_status
        bigint execution_time_ms
    }

    COVERAGE_REPORTS {
        int coverage_id PK
        int scan_id FK
        decimal line_coverage
        decimal branch_coverage
        decimal method_coverage
        decimal class_coverage
    }

    CODE_FIXES {
        int fix_id PK
        int issue_id FK
        text original_code
        text suggested_code
        string approval_status
        string validation_status
        datetime created_at
    }
```

### Table Specifications
- **`users`:** Stores authentication credentials with salted BCrypt password hashes.
- **`repositories`:** Tracks cloned GitHub projects, branch designations, and analyzed commit hashes.
- **`scans`:** Scan execution records, status (`PENDING`, `RUNNING`, `COMPLETED`, `FAILED`), and calculated quality score.
- **`issues`:** Static analysis and security findings categorized by severity (`CRITICAL`, `MAJOR`, `MINOR`, `INFO`).
- **`test_cases`:** Details of Black Box and White Box unit executions, including status and timings.
- **`coverage_reports`:** JaCoCo metrics (line, branch, method, and class percentages).
- **`code_fixes`:** Suggested modifications, approval flags (`PENDING`, `APPROVED`, `REJECTED`), and validation status (`NOT_TESTED`, `PASSED`, `FAILED`).

---

## 11. Setup & Installation

### Prerequisites
- **JDK 17 or higher** (Oracle JDK, Eclipse Temurin, or OpenJDK).
- **Apache Maven 3.8+** installed and available on system `PATH`.
- **MySQL Server 8.0+** running locally or accessible via network.
- **Git CLI 2.30+** installed.
- Internet connectivity for repository cloning and OSV dependency checking.

### Step 1: Clone the CodeGuard Repository
```bash
git clone https://github.com/your-username/CodeGuard.git
cd CodeGuard
```

### Step 2: Initialize MySQL Database
Log into MySQL and execute the schema initialization script:
```bash
mysql -u root -p < database.sql
```
*(Or execute `database.sql` within MySQL Workbench).*

### Step 3: Configure Database Credentials
Create `src/main/resources/application.properties` from the provided example:
```properties
db.url=jdbc:mysql://localhost:3306/codeguard_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=YOUR_MYSQL_PASSWORD

# Optional AI Configuration (Leave blank if running 100% offline)
ai.provider=gemini
ai.api.key=YOUR_OPTIONAL_API_KEY
```

> **Security Reminder:** Never commit real database passwords or API keys to version control.

### Step 4: Build the Application
```bash
mvn clean install
```

### Step 5: Launch CodeGuard
```bash
mvn exec:java -Dexec.mainClass="com.codeguard.Main"
```

---

## 12. Development Roadmap

```mermaid
gantt
    title CodeGuard Development Phases
    dateFormat  YYYY-MM-DD
    section Phase 1 - Foundation
    Maven setup, DB Schema & Swing Shell :2026-01-01, 7d
    section Phase 2 - Git Integration
    JGit cloner, branch selector & file tree :7d
    section Phase 3 - Static Analysis
    JavaParser AST, PMD, SpotBugs & CPD :10d
    section Phase 4 - Security Engine
    Secret scanner, injection rules & OSV :7d
    section Phase 5 - Black Box Tests
    JUnit 5 discovery & test generator :7d
    section Phase 6 - White Box Tests
    JaCoCo runner & coverage analyzer :7d
    section Phase 7 - Code Cleaning
    Google Java Format, diff viewer & validation :7d
    section Phase 8 - Project Level
    Multi-module checks & API analysis :7d
    section Phase 9 - AI Assistant
    Gemini / OpenAI optional advisory :5d
    section Phase 10 - Reporting
    PDF/CSV export, Dashboard polish :5d
```

- **Phase 1 — Project Foundation:** Establish Maven configuration, MySQL schema, JDBC connection pooling, user authentication (registration/login), and core Swing application window.
- **Phase 2 — GitHub Integration:** Validate URLs, clone repositories with JGit/Git, build repository file tree viewer, and extract project metadata.
- **Phase 3 — Static Analysis:** Integrate JavaParser AST visitors, PMD rules, SpotBugs detectors, cyclomatic complexity calculations, and CPD duplication analyzer.
- **Phase 4 — Security Analysis:** Implement secret scanner, SQL injection detector, and query OSV/OWASP databases for dependency CVEs.
- **Phase 5 — Black Box Testing:** JUnit 5 launcher, automated BVA and equivalence partition scenario generation.
- **Phase 6 — White Box Testing:** JaCoCo instrumentation, coverage extraction (line/branch), and visual code coverage highlighting.
- **Phase 7 — Code Cleaning:** Implement Google Java Format, interactive side-by-side diff viewer, and sandbox validation pipeline.
- **Phase 8 — Project-Level Analysis:** Inter-module dependency graphs, REST controller mapping, and incremental scanning.
- **Phase 9 — Optional AI Assistant:** Gemini/OpenAI integration for plain-English explanations and fix proposals.
- **Phase 10 — Reports & Final Validation:** PDF/CSV generation, comprehensive dashboard visualization, and multi-project verification.

---

## 13. Core Java Concepts Demonstrated

| Core Java Concept | Concrete Implementation in CodeGuard |
| :--- | :--- |
| **Classes & Objects** | Encapsulated domain entities: `User`, `Repository`, `CodeIssue`, `TestCase`, `CodeFix` |
| **Encapsulation** | Private field access via getters/setters, state validation logic, secure credential handling |
| **Inheritance** | Base `CodeAnalyzer` class extended by `JavaParserAnalyzer`, `BugDetector`, `SecurityAnalyzer` |
| **Abstraction** | Interfaces defining contracts: `Analyzer`, `TestRunner`, `ReportExporter`, `VulnerabilityChecker` |
| **Polymorphism** | Invoking polymorphic `analyze(Path file)` across distinct analyzer types |
| **Method Overloading** | Overloaded `scan(Repository repo)` and `scan(Repository repo, AnalysisConfig config)` |
| **Method Overriding** | Custom visitor methods in JavaParser `VoidVisitorAdapter<Void>` |
| **Exception Handling** | Granular recovery from git network errors, malformed syntax trees, and SQL disconnects |
| **Custom Exceptions** | Domain-specific exception hierarchy: `AnalysisException`, `GitCloneException` |
| **Packages** | Clean, layered packaging separating UI, controllers, services, DAOs, and analyzers |
| **Multithreading** | Parallel AST analysis of Java source files using thread pools |
| **ExecutorService** | Controlled fixed-thread pool management (`Executors.newFixedThreadPool`) |
| **Collections Framework** | `List<CodeIssue>`, `Map<String, List<CodeIssue>>`, `Set<String>` for visited classes |
| **Generics** | Type-safe generic wrappers (`ApiResponse<T>`, `DaoResult<T>`) |
| **File I/O (NIO.2)** | `Files.walk()`, `BufferedReader`, `Path` operations for tree traversal and report exports |
| **JDBC** | `PreparedStatement`, `ResultSet`, connection lifecycle, and transactional commit/rollback |
| **Synchronization** | Thread-safe aggregation of scan findings across concurrent workers |
| **Java Streams** | Filtering and grouping findings by severity using `Stream`, `filter()`, `collect(groupingBy())` |
| **SwingWorker** | Offloading long-running cloning, scanning, and testing to background worker threads |

---

## 14. Security & Safe Execution Guidelines

Because downloaded repositories represent arbitrary and untrusted third-party code, CodeGuard enforces strict security guardrails:

- **No Blind Code Execution:** Static analysis parses source code into an AST; it never invokes `main()`, compiles unknown bytecode, or triggers arbitrary user scripts.
- **User Authorization Required:** Dynamic test execution and JaCoCo coverage require explicit user confirmation before executing any project build tools.
- **Path Traversal Protection:** All repository file operations validate normalized paths to ensure files remain strictly within `workspace/repositories/`.
- **Non-Destructive Fixes:** Code cleaning suggestions are rendered in memory and tested on a disposable working copy. The master branch is never altered automatically.
- **Credential Protection:** User database passwords are encrypted with salted hashes (BCrypt). Database credentials reside in non-committed property files or environment variables.
- **Data Privacy:** Source code is analyzed locally. Code is never transmitted to third-party AI endpoints without explicit user action and API key provisioning.

---

## 15. Limitations

- **Java Focus (v1.0):** Analysis is tailored to Java repositories; other languages (Python, JavaScript) are scheduled for future iterations.
- **Static Analysis Inherent Limits:** Static analysis highlights suspicious patterns and code smells; it cannot mathematically guarantee the occurrence or absence of all runtime errors.
- **Potential False Positives:** Pattern-based checks (especially security heuristics) may flag safe constructs that require developer discretion.
- **Dynamic Test Dependencies:** Black box and white box execution depend on target repositories compiling cleanly and having satisfied external dependencies (databases, environment variables).
- **Coverage Scope:** JaCoCo measures line, instruction, and branch coverage; it does not constitute full path coverage or mutation testing.
- **AI Output Advisory:** Suggestions generated by optional AI providers are advisory and require human code review and automated test validation.

---

## 16. Future Enhancements

- **Multi-Language Analyzers:** Extend AST parsing and linting to Python, JavaScript, TypeScript, and Go.
- **GitHub PR Integration:** Automated commenting of findings directly onto GitHub Pull Requests via GitHub REST API.
- **CI/CD Headless Mode:** Headless CLI runner for integration into GitHub Actions, GitLab CI, and Jenkins.
- **Architecture & Dependency Visualizer:** Interactive graphical visualizer depicting class call graphs and package dependencies using JGraphX or JavaFX canvas.
- **Mutation Testing:** Mutation testing integration (PITest) to measure test suite quality beyond line coverage.
- **Web-Based Cloud Dashboard:** Web portal companion for team-wide code reviews and organizational scan policies.

---

## 17. Phase 1 Foundation – Implementation & Verification Status

### 17.1 Implementation Summary
Phase 1 establishes the foundational enterprise Core Java architecture, database schema, secure authentication pipeline, and desktop user interface:

- **Technology Foundation:** Java 17 LTS, Apache Maven build structure, layered MVC-Service-DAO design.
- **Security & Cryptography:** Salted BCrypt password hashing (`PasswordUtil.java`) with work factor 12. Protection against account enumeration through uniform error feedback.
- **Database Architecture:** MySQL 8+ relational storage (`codeguard_db`), dedicated `users` table with unique constraints, indexes, and full SQL injection prevention using JDBC `PreparedStatement`.
- **Desktop Graphical Interface:** Modern Java Swing presentation layer featuring:
  - `LoginFrame`: Branded authentication portal with input sanitization and keyboard shortcuts (`Enter` to submit).
  - `RegisterFrame`: Account registration with client-side format checks (email regex, min 8-char password, confirmation parity).
  - `DashboardFrame`: Executive dashboard displaying active user identity, system metric cards, activity logs, and a marked "Coming Soon" repository analysis preview.
  - Responsive threading: Asynchronous task delegation via `SwingWorker` ensuring zero UI freezing during database operations.
- **Automated Verification:** Comprehensive test suite covering BCrypt hashing, credential verification, validation rules, Mockito-isolated service logic, and full DAO persistence operations.

### 17.2 Directory & Class Layout
```text
src/
├── main/
│   ├── java/com/codeguard/
│   │   ├── Main.java                        # System Look & Feel and GUI Launcher
│   │   ├── config/
│   │   │   └── DBConnection.java            # Thread-safe JDBC Connection Manager
│   │   ├── model/
│   │   │   └── User.java                    # Encapsulated User Domain Entity
│   │   ├── dao/
│   │   │   └── UserDAO.java                 # PreparedStatement User CRUD Operations
│   │   ├── service/
│   │   │   └── AuthService.java             # Business Logic, Input Validation & Sessions
│   │   ├── controller/
│   │   │   └── AuthController.java          # Asynchronous SwingWorker UI Mediator
│   │   ├── ui/
│   │   │   ├── LoginFrame.java              # Swing Authentication Screen
│   │   │   ├── RegisterFrame.java           # Swing Account Creation Screen
│   │   │   └── DashboardFrame.java          # Swing System Overview & Metrics Screen
│   │   ├── exception/
│   │   │   └── DatabaseException.java       # Custom Database Exception Wrapper
│   │   └── util/
│   │       └── PasswordUtil.java            # BCrypt Hash & Match Utilities
│   └── resources/
│       └── application.properties.example   # Database Configuration Template
└── test/
    └── java/com/codeguard/
        ├── PasswordUtilTest.java            # Unit tests: BCrypt hashing, salting, matching
        ├── AuthServiceTest.java             # Unit tests: Mockito-isolated validation & auth
        └── UserDAOTest.java                 # Integration tests: Connection, constraints & CRUD
```

### 17.3 Database Installation & Configuration

#### Step 1: Initialize MySQL Schema
Execute `database.sql` to establish `codeguard_db` and the `users` table:
```bash
mysql -u root -p < database.sql
```

#### Step 2: Configure Connection Parameters
Set environment variables or create `src/main/resources/application.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/codeguard_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=YOUR_PASSWORD_HERE
db.timeout=5
```
Alternatively, set shell environment variables:
```bash
export CODEGUARD_DB_URL="jdbc:mysql://localhost:3306/codeguard_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export CODEGUARD_DB_USER="root"
export CODEGUARD_DB_PASSWORD="your_password"
```

### 17.4 Build, Test, and Execution Commands

#### Compile and Package:
```bash
mvn clean compile
mvn package
```

#### Run Unit & Integration Tests:
```bash
mvn test
```

#### Launch Desktop Application:
```bash
mvn exec:java -Dexec.mainClass="com.codeguard.Main"
```

### 17.5 Phase 1 Completion Checklist
- [x] Maven `pom.xml` with Java 17, MySQL Connector/J, jBCrypt, JUnit 5, Mockito, and H2 test fallback.
- [x] Initialized MySQL `database.sql` script with `users` schema and roadmap tables.
- [x] Thread-safe `DBConnection.java` with credential sanitization and fail-soft availability checks.
- [x] `PasswordUtil.java` implementing BCrypt salting and verification.
- [x] PreparedStatement-based `UserDAO.java` preventing SQL injection.
- [x] Validation-enforcing `AuthService.java` preventing account enumeration.
- [x] Non-blocking `AuthController.java` with SwingWorker background execution.
- [x] Modern Swing GUI: `LoginFrame`, `RegisterFrame`, and `DashboardFrame`.
- [x] Unit test suites (`PasswordUtilTest`, `AuthServiceTest`) with 100% offline Mockito isolation.
- [x] Integration test suite (`UserDAOTest`) verifying live MySQL or MySQL-mode embedded schema.

---

## 18. Phase 2 – GitHub Repository Management & Integration Status

### 18.1 Implementation Summary
Phase 2 delivers the complete GitHub Repository Management module for CodeGuard:

- **URL Validation & Extraction (`GitHubURLValidator.java`):**
  - Validates HTTPS GitHub repository URLs (`https://github.com/owner/repository` and `https://github.com/owner/repository.git`).
  - Rejects malformed and non-GitHub platforms (GitLab, Bitbucket) with explicit error descriptions.
  - Automatically parses `owner` and `repositoryName`, and generates canonical clone URLs.
- **Sandboxed JGit Cloning (`GitRepositoryManager.java`):**
  - Clones public repositories programmatically into `workspace/repositories/owner_repository/`.
  - Non-blocking execution via `SwingWorker` with real-time `ProgressMonitor` updates.
  - Enforces workspace containment and defends against filesystem path traversal attacks (`RepositoryScanner.isPathSafe`).
  - Safe re-use: Existing clones are detected and inspected rather than overwritten or deleted.
- **Remote & Local Branch Management (`BranchManager.java`):**
  - Queries available branches across `refs/heads/` and `refs/remotes/origin/`.
  - Performs clean checkouts (`git.checkout()`) and resolves full 40-character SHA-1 commit hashes.
- **Structural Inspection & Build System Detection (`RepositoryScanner.java`, `RepositoryMetadataExtractor.java`):**
  - Recursively counts total files, directories, and repository disk size using Java NIO.2 `Files.walkFileTree()`.
  - Distinguishes standard Java sources (`.java`) from test files (`*Test.java`, `*TestCase.java`, `src/test/`).
  - Identifies build configurations:
    - `pom.xml` ➔ `MAVEN`
    - `build.gradle` / `build.gradle.kts` / `settings.gradle` ➔ `GRADLE`
    - Both present ➔ `BOTH`
    - Neither ➔ `UNKNOWN`
  - Safe operation: Build scripts are never executed automatically.
  - Skips generated and build directories (`.git`, `target`, `build`, `.gradle`, `out`, `node_modules`).
- **Database Persistence (`RepositoryDAO.java`):**
  - Stores user repositories in MySQL `codeguard_db.repositories`.
  - Enforces account-level uniqueness: `UNIQUE(user_id, repository_url)`.
  - Non-destructive removal: Deleting a repository record from CodeGuard removes the database entry while leaving local files safe.
- **Swing User Interface (`RepositoryFrame.java`, `RepositoryDetailsFrame.java`, `RepositoryTreePanel.java`):**
  - `RepositoryFrame`: URL input, cloning progress bar, list of registered repositories with quick stats.
  - `RepositoryDetailsFrame`: Full inspection view with branch selector dropdown, mini stat cards (Build system, Java files, Test files, Size, Commits), and directory explorer.
  - `RepositoryTreePanel`: Swing `JTree` with context-aware icons (☕ Java class, 🧪 Test class, ⚙️ Build file, 📁 Folder) and file selection hooks for Phase 3 analyzers.

### 18.2 Directory & Class Layout (Phase 2 Additions)
```text
src/main/java/com/codeguard/
├── github/
│   ├── GitHubURLValidator.java            # Strict regex validation and owner/repo parsing
│   ├── GitRepositoryManager.java          # JGit clone manager and sandbox containment
│   ├── BranchManager.java                 # Branch listing, checkout, and commit resolution
│   ├── RepositoryMetadataExtractor.java   # NIO.2 filesystem traversal and metrics
│   └── RepositoryScanner.java             # File classification, test detection, and build checks
├── model/
│   └── Repository.java                    # Domain model with database and inspection metrics
├── dao/
│   └── RepositoryDAO.java                 # User-scoped JDBC PreparedStatement repository CRUD
├── service/
│   └── RepositoryService.java             # Workflow orchestration (validation -> clone -> persist)
├── controller/
│   └── RepositoryController.java          # SwingWorker mediator for non-blocking Git/DB operations
└── ui/
    ├── RepositoryFrame.java               # Repository management list and clone screen
    ├── RepositoryDetailsFrame.java        # Detailed repository inspection and branch manager
    └── RepositoryTreePanel.java           # JTree directory hierarchy explorer with file hooks
```

### 18.3 Database Schema Updates
```sql
CREATE TABLE IF NOT EXISTS repositories (
    repository_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    repository_name VARCHAR(150) NOT NULL,
    repository_owner VARCHAR(100) NOT NULL,
    repository_url VARCHAR(500) NOT NULL,
    local_path VARCHAR(500) NOT NULL,
    branch_name VARCHAR(100) NOT NULL DEFAULT 'main',
    commit_hash VARCHAR(64) DEFAULT NULL,
    build_system VARCHAR(50) DEFAULT 'UNKNOWN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_repos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_user_repo_url UNIQUE (user_id, repository_url)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 18.4 How to Add and Clone a Repository
1. Launch CodeGuard and log in.
2. From the Dashboard, click **"Manage & Clone Repositories"**.
3. In the Repository Management screen, enter a valid public GitHub URL:
   - `https://github.com/owner/repository`
   - `https://github.com/owner/repository.git`
4. Click **"Clone Repository"**. A progress bar tracks the download in the background.
5. Once completed, the repository appears in your managed table. Double-click or select **"View Details & Files"** to explore the file tree, change branches, and view file counts.

### 18.5 Known Limitations (Phase 2 Scope)
- Public repositories are supported without requiring authentication tokens. Private repository credentials management will be introduced in subsequent releases.
- AST code parsing, static analysis, and bug detection are disabled and marked as "Coming Soon in Phase 3".
- Build files are detected structurally; no build scripts or plugins are executed automatically.

### 18.6 Phase 2 Completion Checklist
- [x] JGit 6.8+ integrated into Maven build.
- [x] GitHub URL validation with owner/repo extraction and rejection of unsupported formats.
- [x] JGit cloning into `workspace/repositories/owner_repo/` with path traversal defense.
- [x] Branch listing, branch switching, and commit SHA resolution.
- [x] Build system detection (`MAVEN`, `GRADLE`, `BOTH`, `UNKNOWN`).
- [x] Accurate file classification (Java source vs test files vs ignored build artifacts).
- [x] `RepositoryTreePanel` directory explorer with custom icon renderers.
- [x] User-scoped repository database operations in MySQL via `RepositoryDAO`.
- [x] Seamless Dashboard navigation with live repository counts.
- [x] 100% automated test coverage across 56 tests (`mvn test`).

---

## 19. Phase 3 – Static Code Analysis, Bug Detection & AI Integration Status

### 19.1 Architecture & Implementation Overview
Phase 3 expands CodeGuard from a repository manager into a high-performance **Java Static Code Analysis and AI-powered Code Intelligence platform**. The engine parses Java Abstract Syntax Trees (AST) using JavaParser 3.25+, evaluates an extensive battery of deterministic bug and code smell detectors, and integrates Google Gemini and OpenAI APIs through a centralized, offline-safe intelligence layer.

```text
com/codeguard/
├── analyzer/
│   ├── CodeAnalyzer.java                   # Base static analysis visitor contract
│   ├── JavaParserAnalyzer.java             # AST parsing & execution orchestrator
│   ├── BugDetector.java                    # Composite runner for bug inspection rules
│   ├── NullPointerDetector.java            # NP_DEREFERENCE & NP_NULL_RETURN rules
│   ├── DivisionByZeroDetector.java         # ARITH_DIVIDE_BY_ZERO rules
│   ├── ArrayIndexDetector.java             # ARR_NEGATIVE_INDEX rules
│   ├── ExceptionHandlingDetector.java      # EXC_EMPTY_CATCH, EXC_THROWABLE, EXC_NPE rules
│   ├── ResourceLeakDetector.java           # RES_UNCLOSED_RESOURCE rules
│   ├── ComplexityAnalyzer.java             # McCabe Cyclomatic Complexity (> 10 warning, > 20 critical)
│   ├── CodeSmellDetector.java              # Long methods, large classes, deep nesting, param count
│   ├── UnusedImportDetector.java           # Unreferenced import statement detection
│   ├── DuplicateDetector.java              # Normalized token method clone & duplication detection
│   └── AnalysisCoordinator.java           # Multi-threaded ExecutorService worker pool
│
├── ai/
│   ├── AIConfig.java                       # Provider selection, models, API keys & timeouts
│   ├── AIResponse.java                     # Standardized result carrier
│   ├── AIProvider.java                     # Common LLM backend interface
│   ├── GeminiProvider.java                 # Google Gemini REST API client
│   ├── OpenAIProvider.java                 # OpenAI Chat Completions REST API client
│   ├── AIPromptManager.java                # Specialized prompt engineering templates
│   ├── AIService.java                      # Centralized intelligence router (100% offline-safe)
│   ├── AICodeAnalyzer.java                 # AI finding explanation facade
│   ├── AIFixSuggester.java                 # AI code refactoring & fix facade
│   └── AICodeReviewer.java                 # Whole-file AI architectural reviewer
│
├── dao/
│   ├── ScanDAO.java                        # Scans table persistence and query operations
│   └── IssueDAO.java                       # Issues table batch persistence and severity filters
│
├── service/
│   └── AnalysisService.java                # End-to-end scan lifecycle & AI orchestration
│
├── controller/
│   └── AnalysisController.java             # SwingWorker asynchronous EDT bridge
│
└── ui/
    ├── AnalysisFrame.java                  # Main static analysis workspace frame
    ├── AnalysisResultsPanel.java           # Filterable table with severity badges & search
    ├── CodeViewerPanel.java                # Line-numbered syntax viewer with line highlight
    ├── AIExplanationPanel.java             # AI assistant panel with explanation & fix actions
    └── IssueDetailsFrame.java              # Comprehensive modal dialog for single-issue review
```

### 19.2 Core Static Analysis Detectors
| Detector | Rule ID | Severity | Description |
|---|---|---|---|
| **NullPointerDetector** | `NP_DEREFERENCE_OF_NULL` | CRITICAL | Variable dereferenced inside an explicit `null` branch |
| | `NP_NULL_RETURN_DEREFERENCE` | HIGH | Chained method invocation on potentially null return (e.g. `System.getProperty()`) |
| **DivisionByZeroDetector** | `ARITH_DIVIDE_BY_ZERO` | CRITICAL | Division or modulo by literal zero |
| **ArrayIndexDetector** | `ARR_NEGATIVE_INDEX` | CRITICAL | Array accessed with a negative literal index (causes `ArrayIndexOutOfBoundsException`) |
| **ExceptionHandlingDetector** | `EXC_EMPTY_CATCH_BLOCK` | HIGH | Catch block completely empty |
| | `EXC_PRINT_STACK_TRACE` | MEDIUM | Exception swallowed with only `printStackTrace()` |
| | `EXC_CATCH_THROWABLE` | HIGH | Catching raw `java.lang.Throwable` (intercepts JVM fatal errors) |
| | `EXC_CATCH_NPE` | MEDIUM | Catching `NullPointerException` directly instead of validating |
| **ResourceLeakDetector** | `RES_UNCLOSED_RESOURCE` | HIGH | `AutoCloseable` resource instantiated without try-with-resources or `close()` |
| | `RES_MANUAL_CLOSE` | LOW | Resource manually closed instead of leveraging try-with-resources |
| **ComplexityAnalyzer** | `METRIC_CYCLOMATIC_COMPLEXITY` | MEDIUM / HIGH | McCabe metric > 10 (decision points + 1) |
| **CodeSmellDetector** | `SMELL_LONG_METHOD` | MEDIUM | Method exceeding 50 lines of code |
| | `SMELL_LARGE_CLASS` | MEDIUM | Class exceeding 500 lines of code |
| | `SMELL_EXCESSIVE_PARAMETERS` | LOW | Method with more than 5 parameters |
| | `SMELL_DEEP_NESTING` | MEDIUM | Statement nested deeper than 4 control flow levels |
| | `BUG_ASSIGNMENT_IN_CONDITION` | HIGH | Assignment `=` inside `if` conditional expression |
| **UnusedImportDetector** | `UNUSED_IMPORT` | LOW | Unreferenced import statements in compilation unit |
| **DuplicateDetector** | `DUPLICATION_EXACT_METHOD` | MEDIUM | Method with identical normalized statements as another method |

### 19.3 AI Integration Architecture & Offline-First Design
- **Offline Guarantee:** Static analysis runs with 100% independence from external networks and API keys. When unconfigured, the UI clearly displays `[Offline Mode]` and helpful configuration instructions without blocking analysis.
- **Provider Switching:** Pluggable design supports both **Google Gemini** (`gemini-1.5-flash`) and **OpenAI** (`gpt-4o-mini`).
- **Configurable Credentials:** Set via environment variables (`GEMINI_API_KEY`, `OPENAI_API_KEY`, `CODEGUARD_AI_PROVIDER`) or `application.properties`.
- **Interactive Assistance:** In `AnalysisFrame` and `IssueDetailsFrame`, users can click:
  - **"✨ Explain Finding"**: Explains root causes, runtime consequences, and prevention strategies.
  - **"🛠️ Suggest Fix"**: Returns clean refactored Java code with explanations.

### 19.4 Phase 3 Completion Checklist
- [x] JavaParser 3.25+ AST visitor framework integrated.
- [x] 10 distinct rule detectors for bugs, code smells, complexity, and duplicate code.
- [x] Resilient `JavaParserAnalyzer` with syntax error recovery.
- [x] Multi-threaded `AnalysisCoordinator` using `ExecutorService` and real-time progress callbacks.
- [x] MySQL schema activated for `scans` and `issues` tables with `ScanDAO` and `IssueDAO`.
- [x] Batch persistence and transactional safety for issue collections.
- [x] Centralized, offline-safe `AIService` supporting Google Gemini and OpenAI REST APIs.
- [x] Responsive Java Swing UI (`AnalysisFrame`, `AnalysisResultsPanel`, `CodeViewerPanel`, `AIExplanationPanel`, `IssueDetailsFrame`).
- [x] Active "Analyze Repository" button in `RepositoryDetailsFrame`.
- [x] 80 automated unit & integration tests passing (`mvn test`) with embedded H2 fallback for zero-dependency CI.

---

## 20. Phase 4 – Security Vulnerability & Dependency Scanning

CodeGuard implements AST-level security vulnerability detection and third-party dependency analysis with zero external network requirement.

### 20.1 Security Detectors (`com.codeguard.security`)
* **SecretDetector**: Scans variable declarations and string literals using regular expressions for AWS access keys (`AKIA...`), GitHub Personal Access Tokens (`ghp_...`, `gho_...`), JSON Web Tokens (`eyJ...`), cryptographic private key blocks (`BEGIN PRIVATE KEY`), and hardcoded password strings.
* **SQLInjectionDetector**: Identifies dynamic SQL string concatenation in JDBC `Statement.execute/executeQuery/executeUpdate`, `Connection.prepareStatement`, and string variable assignments containing SQL keywords (`SELECT`, `INSERT`, `UPDATE`, `DELETE`, `FROM`, `WHERE`).
* **PathTraversalDetector**: Detects unsanitized user inputs supplied to `java.io.File`, `java.nio.file.Path`, and `Paths.get()`.
* **WeakCryptoDetector**: Identifies obsolete cryptographic algorithms (`MD5`, `SHA-1`, `DES`, `RC4`) and insecure pseudorandom generators (`java.util.Random` instead of `SecureRandom`).
* **DependencyScanner**: Parses dependencies from Maven `pom.xml` and Gradle build scripts.
* **OSVClient**: Evaluates dependency coordinates against the Google Open Source Vulnerabilities (OSV) REST API and a curated built-in offline advisory database (covering critical CVEs including Log4Shell `CVE-2021-44228`, Spring4Shell `CVE-2022-22965`, Fastjson `CVE-2017-18349`, SnakeYAML `CVE-2022-25857`, and Commons-Collections `CVE-2015-7501`).
* **SecurityFrame (Swing UI)**: Full-featured dark-themed dashboard providing KPI cards, filterable tables for source code security issues and dependency CVEs, syntax-highlighted code viewers, and AI remediation guidance.

---

## 21. Phase 5 & 6 – Automated Testing & JaCoCo Coverage

CodeGuard integrates automated Black Box test generation, timeout-controlled JUnit test execution, White Box decision analysis, and JaCoCo coverage processing.

### 21.1 Testing Engine (`com.codeguard.testing`)
* **BoundaryValueAnalyzer**: Generates boundary values for numeric primitives: minimum values, -1, 0, +1, maximum values.
* **EquivalencePartitionAnalyzer**: Partitions inputs into valid and invalid equivalence classes for strings (null, empty, whitespace, valid, oversized), booleans (`true`, `false`), and collections.
* **TestCaseGenerator**: Parses Java AST method signatures to generate candidate JUnit 5 test cases and boundary test suites.
* **JUnitTestRunner**: Sandboxed, timeout-controlled test runner enforcing a 5000ms execution limit per test to prevent infinite loops.
* **TestResultAnalyzer**: Compiles test execution metrics: total, passed, failed, errors, pass percentage, and total duration.
* **BranchCoverageAnalyzer**: Inspects AST control structures (`if`, `for`, `while`, `do-while`, `switch`, ternary `?:`, `&&`, `||`) to extract decision branches.
* **JaCoCoIntegration**: Parses JaCoCo XML reports (`jacoco.xml`) if available, extracting instruction, branch, line, complexity, and method coverage data.
* **CoverageAnalyzer**: Calculates structural coverage metrics and highlights uncovered branches and methods.
* **TestingFrame (Swing UI)**: Interactive testing studio featuring test scenario execution, AI-driven JUnit test generation, and JaCoCo coverage progress bars with actionable testing recommendations.

---

## 22. Phase 7 – Automated Code Cleaning & Sandboxed Fix Validation

### 22.1 Cleaner Engine (`com.codeguard.cleaner`)
* **FormattingService**: Safely parses AST compilation units to detect and eliminate unused imports and format source code indentation.
* **RefactoringService**: Proposes automated refactoring transformations for common static analysis defects (try-with-resources conversion, null-safety checks, exception logging recovery).
* **CodeDiffViewer**: Computes unified line-by-line diff representations with standard `+` (added) and `-` (removed) markers.
* **FixValidationService**:
  > [!IMPORTANT]
  > **Zero-Risk Repository Protection**: Original user repository files are strictly read-only and never overwritten. Approved fixes are copied to an isolated sandbox at `workspace/.codeguard_sandbox/<repo_id>/`, verified with JavaParser for syntax errors, and scanned for regressions before user acceptance.
* **CleanerFrame (Swing UI)**: Split-pane review interface offering unified diff previews, side-by-side comparisons, one-click sandbox validation, approve/reject workflow, and AI refactoring refinement.

---

## 23. Phase 8 – Cross-Module & Architecture Analysis

CodeGuard inspects architectural integrity, project structure, coupling metrics, and enterprise frameworks.

### 23.1 Architecture Components (`com.codeguard.architecture`)
* **ModuleDetector**: Discovers Maven multi-module hierarchies (`<modules>` in parent `pom.xml`) and Gradle multi-project setups (`include '...'` in `settings.gradle`).
* **PackageDependencyAnalyzer**: Constructs inter-package dependency graphs and detects architectural circular package dependency cycles using depth-first search (DFS).
* **CouplingAnalyzer**: Computes Robert C. Martin's package coupling metrics:
  $$\text{Afferent Coupling } (Ca) = \text{Incoming package dependencies}$$
  $$\text{Efferent Coupling } (Ce) = \text{Outgoing package dependencies}$$
  $$\text{Instability Index } (I) = \frac{Ce}{Ca + Ce} \quad (I \in [0, 1])$$
* **EndpointDetector**: Discovers REST endpoints in Spring Web (`@RestController`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@RequestMapping`) and JAX-RS (`@Path`, `@GET`, `@POST`, `@PUT`, `@DELETE`).
* **EntityRelationshipDetector**: Detects JPA and Hibernate database entities (`@Entity`, `@Table`) and maps entity associations (`@ManyToOne`, `@OneToMany`, `@ManyToMany`, `@OneToOne`).
* **ArchitectureFrame (Swing UI)**: Visual architecture dashboard displaying module trees, circular dependency alerts, Martin coupling metrics, searchable REST endpoint catalogues, and JPA entity relationship graphs.

---

## 24. Phase 9 – Centralized AI Intelligence Facades

CodeGuard integrates **Google Gemini** and **OpenAI** through clean modular facades (`com.codeguard.ai`):
* **AICodeAnalyzer**: Explains detected bugs, runtime consequences, and prevention strategies.
* **AIFixSuggester**: Proposes refactored code fixes tailored to detected static analysis rules.
* **AICodeReviewer**: Performs comprehensive code reviews for single classes or entire repositories.
* **AITestGenerator**: Synthesizes JUnit 5 unit tests with edge-case and boundary coverage.
* **AICodeCleaner**: Generates modern Java 17+ clean code refactorings.
* **AISecurityAssistant**: Details threat models, exploitability, and remediation guides for security vulnerabilities and CVEs.
* **AIReportGenerator**: Generates executive repository summaries and 30-day technical roadmaps.
* **Audit Logging**: Every AI query is automatically recorded in the `ai_interactions` database table via `AIHistoryDAO` with timestamps, model name, prompt text, response text, and execution latency in milliseconds.

---

## 25. Phase 10 – Quality Score, Reports & Final UI Integration

### 25.1 Standardized Quality Score (`com.codeguard.report`)
CodeGuard computes a standardized 0–100 repository health index based on 4 weighted dimensions:

$$\text{Quality Score} = \text{Bug Score (30\%)} + \text{Code Smell Score (25\%)} + \text{Security Score (25\%)} + \text{Test Coverage Score (20\%) }$$

| Dimension | Max Points | Evaluation Criteria |
|---|---|---|
| **Bugs & Defects** | 30 | -5 pts per High/Critical bug, -2 pts per Medium bug |
| **Code Quality & Smells** | 25 | -0.5 pts per code smell or complexity alert |
| **Security & CVEs** | 25 | -10 pts per Critical vulnerability, -5 pts per High vulnerability |
| **Test Coverage** | 20 | Directly proportional to percentage of line coverage ($Coverage\% \times 0.20$) |

* **Letter Grades**:
  * **A**: 90.0 – 100.0 (Production-grade, highly reliable)
  * **B**: 80.0 – 89.9 (Good quality, minor defects)
  * **C**: 70.0 – 79.9 (Acceptable, moderate technical debt)
  * **D**: 60.0 – 69.9 (High defect density, security risks)
  * **F**: Below 60.0 (Unstable, critical vulnerabilities present)

### 25.2 Reporting Engine
* **Pure Core Java PDF Generator (`PDFReportGenerator`)**: Generates valid PDF 1.4 byte documents without third-party PDF library dependencies. Includes title headers, repository metadata, health score card with grade, top findings table, security audit section, and action plans.
* **CSV Report Generator (`CSVReportGenerator`)**: Produces RFC-4180 compliant CSV files with properly escaped quotation marks for static findings, security vulnerabilities, and test execution histories.
* **ReportService**: Coordinates document generation and persists audit records to the `reports` table.
* **ReportsFrame (Swing UI)**: Full report viewer and exporter featuring real-time health score progress bars, document previewer, CSV/PDF export with `JFileChooser`, and AI executive summary generator.
* **SettingsFrame (Swing UI)**: Configuration panel allowing runtime testing and saving of MySQL JDBC connection parameters and AI provider keys.
* **DashboardFrame**: Live aggregated metric cards (`DashboardDAO`) and complete CodeGuard Modules Hub with quick action buttons to launch any module for any connected repository.
* **RepositoryDetailsFrame**: Deep-dive repository explorer with direct launchers for Static Analysis, Security, Testing, Cleaner, Architecture, and Reports.

---

## 26. Database Architecture – 12 Tables Schema

The CodeGuard relational database schema is fully implemented in `database.sql`:

```text
users (user_id, username, password_hash, email, created_at, last_login)
  ├── repositories (repository_id, user_id, repo_name, repo_owner, repo_url, local_path, branch_name, commit_hash, build_system, created_at, updated_at)
  │     ├── scans (scan_id, repository_id, scan_status, total_files, analyzed_files, total_issues, critical_count, high_count, medium_count, low_count, info_count, started_at, completed_at)
  │     │     ├── issues (issue_id, scan_id, file_path, line_number, column_number, rule_id, issue_type, severity, title, description, evidence, recommendation, detection_source, confidence, ai_explanation)
  │     ├── test_cases (test_id, repository_id, scan_id, test_type, target_class, target_method, test_name, input_parameters, expected_result, actual_result, test_status, execution_time_ms, error_message, test_code, created_at)
  │     ├── coverage_reports (coverage_id, repository_id, scan_id, line_coverage, branch_coverage, instruction_coverage, method_coverage, class_coverage, total_lines, covered_lines, total_branches, covered_branches, uncovered_methods, ai_recommendations, created_at)
  │     ├── code_fixes (fix_id, issue_id, repository_id, file_path, original_code, suggested_code, diff_content, fix_description, approval_status, validation_status, validation_details, created_at)
  │     ├── dependency_vulnerabilities (vuln_id, repository_id, scan_id, dependency_name, group_id, artifact_id, current_version, vulnerability_id, severity, cvss_score, description, affected_version_range, recommended_version, source, created_at)
  │     ├── security_issues (security_id, repository_id, scan_id, file_path, line_number, category, severity, title, description, evidence, remediation, created_at)
  │     ├── reports (report_id, repository_id, user_id, report_type, format, file_name, file_path, quality_score, summary, created_at)
  │     ├── analysis_history (history_id, repository_id, scan_id, scan_type, trigger_source, total_issues, duration_ms, created_at)
  ├── ai_interactions (interaction_id, user_id, repository_id, interaction_type, provider, model_used, prompt_text, response_text, latency_ms, success, created_at)
```

---

## 27. Verification & Build Status

* **Total Source Files:** 124 Java classes across layered MVC-Service-DAO architecture.
* **Automated Unit & Integration Tests:** 114 tests passing (`mvn test`).
* **Test Failures / Errors:** **0 failures, 0 errors, 0 skipped**.
* **Packaging:** Cleanly packaged to executable JAR `target/codeguard-1.0.0-SNAPSHOT.jar` via `mvn package`.
* **Zero-Dependency CI:** All tests automatically fall back to an in-memory H2 database (`jdbc:h2:mem:...;MODE=MySQL`) when external MySQL is unavailable.
* **Strict Frontend Compliance:** 100% Java Swing (`JFrame`, `JPanel`, `JTable`, `JSplitPane`, `JTabbedPane`, `JProgressBar`, `SwingWorker`). Zero web, HTML, JavaFX, or Applet dependencies.
* **Security & Safe Sandboxing:** Fixes verified under `workspace/.codeguard_sandbox/<repo_id>/` without modifying original code.
* **Multi-User Isolation:** Every query enforces user ownership through parameterized `PreparedStatement`.

---

## 👨‍💻 Project Information & Authors
* **Project Name:** CodeGuard
* **Platform:** Java Desktop Application (Swing)
* **Target Environment:** Java 17+, macOS / Windows / Linux
* **License:** Educational / Academic Open Source

> *"CodeGuard — Write Better Code. Find Bugs Earlier. Build Reliable Software."*


