# Gradle Multi-Project Builds Summary

## Overview

Multi-project builds in Gradle allow organizing codebases into multiple subprojects for better maintainability, performance, and reuse. As codebases grow, splitting them into smaller, interdependent modules becomes essential.

**Key Concepts:**
- A multi-project build consists of **one root project and one or more subprojects**
- Gradle refers to **modules** as **subprojects**
- Subprojects are interdependent and linked through a single build

## Multi-Project Structure

### Generic Multi-Project Build Architecture

The first diagram shows the conceptual structure of a multi-project build:

```
Generic Multi-Project Build:
┌─────────────────────────────────────────────────────────┐
│ settings.gradle.kts                                     │
│                                                         │
│ Root Project                                            │
│ ┌─────────────────────────────────────────────────────┐ │
│ │ build.gradle.kts* (optional)                        │ │
│ │ libs.version.toml                                   │ │
│ │                                                     │ │
│ │ ┌─────────────┐  ┌─────────────┐  ┌─────────────┐   │ │
│ │ │Sub-Project 1│  │Sub-Project 2│  │Sub-Project 3│   │ │
│ │ │             │  │             │  │             │   │ │
│ │ │build.gradle │  │build.gradle │  │build.gradle │   │ │
│ │ │    .kts     │  │    .kts     │  │    .kts     │   │ │
│ │ └─────────────┘  └─────────────┘  └─────────────┘   │ │
│ └─────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### Basic Directory Structure
A typical multi-project build with three subprojects:

```
.
├── gradlew
├── gradlew.bat
├── settings.gradle(.kts)   // Must include all subprojects
├── sub-project-1
│   └── build.gradle(.kts)  // Each subproject has its own build file
├── sub-project-2
│   └── build.gradle(.kts)
└── sub-project-3
    └── build.gradle(.kts)
```

### Settings File Configuration
The root `settings.gradle(.kts)` file must include all subprojects:

**Kotlin DSL:**
```kotlin
include("sub-project-1", "sub-project-2", "sub-project-3")
```

**Groovy DSL:**
```groovy
include('sub-project-1', 'sub-project-2', 'sub-project-3')
```

**Note:** The order of subproject inclusion does not matter.

## Gradle Build Flow Architecture

The second diagram illustrates how Gradle processes multi-project builds:

```
Project → Gradle → Output
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│ Project     │    │ Gradle      │    │ Output      │
│             │    │             │    │             │
│ settings.   │────│ Cache       │────│ ✓ Test A    │
│ gradle      │    │     ↓       │    │ ✓ Test B    │
│             │    │             │    │ ✓ Test C    │
│ sub-project-│────│ Build Flow  │────│             │
│ 1,2 with    │    │ (Tasks)     │    │ Artifacts:  │
│ build.gradle│    │     ↑       │    │ - JAR files │
│ & source    │    │             │    │ - APK files │
│             │    │ Dependency  │    │ - ZIP files │
│ buildSrc    │────│ Manager     │    │ - WAR files │
│ (optional)  │    │     ↑       │    │             │
│             │    │             │    │ CI Server & │
│             │    │ Plugins     │    │ Repository  │
└─────────────┘    └─────────────┘    └─────────────┘
```

**Key Components:**
- **Cache**: Stores build outputs for performance optimization
- **Build Flow**: Orchestrates task execution across subprojects
- **Dependency Manager**: Resolves and manages dependencies between subprojects
- **Plugins**: Provide additional functionality and tasks
- **Output**: Generated artifacts (JARs, APKs, etc.) and test results

## Multi-Project Paths

### Path Structure
- Project paths start with an optional colon
- Root project is denoted as `:`
- Subproject paths follow the pattern `:sub-project-name`
- Path format: colon-separated sequence of project names

### Task Execution

**By Name:**
- `gradle test` executes the `test` task in all subprojects that have it
- Executes all tasks down the hierarchy with the specified name
- Complains if no such task is found in any traversed subprojects

**By Fully Qualified Name:**
- Use project path + task name: `./gradlew :sub-project-1:build`
- Ensures only the specific subproject's task is executed
- Pattern works for any task: `./gradlew :sub-project-3:tasks`

**Special Task Selectors:**
- Some tasks like `help` or `dependencies` only run on the invoked project to reduce output

## Community Standards for Multi-Project Builds

The third diagram shows the two main community standards side by side:

### 1. Multi-Project Builds using `buildSrc`

```
Multi-project Build - using buildSrc:
┌─────────────────────────────────────────────────────────┐
│ settings.gradle.kts                                     │
│                                                         │
│ Root Project                                            │
│ ┌─────────────────────────────────────────────────────┐ │
│ │ build.gradle.kts* (optional)                        │ │
│ │ libs.version.toml                                   │ │
│ │                                                     │ │
│ │ ┌─────────────┐  ┌─────────────┐                    │ │
│ │ │buildSrc     │  │Sub-Project 1│                    │ │
│ │ │             │  │             │                    │ │
│ │ │build.gradle │  │build.gradle │                    │ │
│ │ │    .kts     │  │    .kts     │                    │ │
│ │ └─────────────┘  └─────────────┘                    │ │
│ │        ↑                                            │ │
│ │ Sub-project containing reusable build logic         │ │
│ │                                                     │ │
│ │                  ┌─────────────┐                    │ │
│ │                  │Sub-Project 2│                    │ │
│ │                  │             │                    │ │
│ │                  │build.gradle │                    │ │
│ │                  │    .kts     │                    │ │
│ │                  └─────────────┘                    │ │
│ └─────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

**Structure:**
```
.
├── gradlew
├── gradlew.bat
├── settings.gradle(.kts)
├── buildSrc                    // Gradle-recognized folder
│   ├── build.gradle.kts
│   └── src/main/*/shared-build-conventions.gradle(.kts)  // Common build logic
├── sub-project-1
│   └── build.gradle(.kts)      // Applies shared conventions
├── sub-project-2
│   └── build.gradle(.kts)      // Applies shared conventions
└── sub-project-3
    └── build.gradle(.kts)      // Applies shared conventions
```

**Key Features:**
- `buildSrc` is automatically recognized by Gradle
- Good place for shared configuration and custom tasks/plugins
- Automatically included as a special subproject if `build.gradle(.kts)` exists
- Easier to get started with but less flexible

### 2. Composite Builds including `build-logic`

```
Composite Build - using includeBuild:
┌─────────────────────────────────────────────────────────┐
│ settings.gradle.kts                                     │
│                                                         │
│ Root Project                                            │
│ ┌─────────────────────────────────────────────────────┐ │
│ │ build.gradle.kts* (optional)                        │ │
│ │ libs.version.toml                                   │ │
│ │                                                     │ │
│ │ ┌─────────────┐  ┌─────────────┐                    │ │
│ │ │build-logic  │  │Sub-Project 1│                    │ │
│ │ │             │  │             │                    │ │
│ │ │settings.    │  │build.gradle │                    │ │
│ │ │gradle.kts   │  │    .kts     │                    │ │
│ │ │┌───────────┐│  └─────────────┘                    │ │
│ │ ││build.gradle││                                    │ │
│ │ ││   .kts    ││                                     │ │
│ │ │└───────────┘│                                     │ │
│ │ └─────────────┘                                     │ │
│ │        ↑                                            │ │
│ │ Separate build containing reusable build logic      │ │
│ │ Can be built by Gradle as its own project           │ │
│ │                                                     │ │
│ │                  ┌─────────────┐                    │ │
│ │                  │Sub-Project 2│                    │ │
│ │                  │             │                    │ │
│ │                  │build.gradle │                    │ │
│ │                  │    .kts     │                    │ │
│ │                  └─────────────┘                    │ │
│ └─────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

**Structure:**
```
.
├── gradlew
├── gradlew.bat
├── settings.gradle(.kts)
├── build-logic                 // Separate Gradle build
│   ├── settings.gradle.kts
│   └── conventions
│       ├── build.gradle.kts
│       └── src/main/kotlin/shared-build-conventions.gradle.kts
├── sub-project-1
│   └── build.gradle(.kts)      // Applies shared conventions
├── sub-project-2
│   └── build.gradle(.kts)      // Applies shared conventions
└── sub-project-3
    └── build.gradle(.kts)      // Applies shared conventions
```

**Settings File Configuration:**
```kotlin
include("sub-project-1", "sub-project-2", "sub-project-3")
includeBuild("build-logic")
```

**Key Features:**
- `build-logic` is a separate Gradle build with its own settings and build files
- Can be located anywhere (not necessarily in project subdirectory)
- Better for sharing logic between builds (not just subprojects)
- Isolates access to shared build logic
- Requires more setup but scales better
- Aligns with Gradle's long-term best practices

### Advanced Composite Build Structure

Complex projects can have multiple composite builds:

```
.
├── gradlew
├── gradlew.bat
├── settings.gradle(.kts)
├── build-logic             // Separate build for shared logic
│   ├── settings.gradle(.kts)
│   └── conventions
│       └── build.gradle(.kts)
├── project-1               // Separate build with 2 subprojects
│   ├── settings.gradle(.kts)
│   ├── client
│   │   └── build.gradle(.kts)
│   └── server
│       └── build.gradle(.kts)
├── project-2               // Separate build with 1 subproject
│   ├── settings.gradle(.kts)
│   └── lib
│       └── build.gradle(.kts)
└── project-3               // Separate build with 3 subprojects
    ├── settings.gradle(.kts)
    ├── app-plugin
    │   └── build.gradle(.kts)
    ├── client-plugin
    │   └── build.gradle(.kts)
    └── server-plugin
        └── build.gradle(.kts)
```

**Benefits:**
- Teams can work on independent builds
- Changes can be tested and validated independently
- Integration testing can be done at the root build level
- Supports independent development and testing workflows

## Visual Comparison: buildSrc vs Composite Builds

The diagrams clearly show the key architectural differences:

### buildSrc Approach:
- **Integration**: `buildSrc` is a special subproject within the root project
- **Recognition**: Automatically recognized by Gradle
- **Scope**: Limited to the current build
- **Build Logic**: Contained within the main project structure

### Composite Build Approach:
- **Separation**: `build-logic` is a completely separate Gradle build
- **Independence**: Has its own `settings.gradle.kts` and can be built independently
- **Flexibility**: Can be located anywhere and shared across multiple builds
- **Scalability**: Better suited for complex, multi-team environments

## Trade-offs Between Approaches

### `buildSrc` Approach
**Pros:**
- Easier to get started with
- Automatically recognized by Gradle
- Simple setup for shared build logic
- No additional configuration needed

**Cons:**
- Less flexible than composite builds
- Limited to single build context
- Cannot be easily shared across different builds
- Tightly coupled to the main project

### Composite Builds (`build-logic`) Approach
**Pros:**
- More scalable and flexible
- Better isolation of build logic
- Can be published and worked on independently
- Aligns with Gradle's long-term best practices
- Supports complex multi-build scenarios
- Can be shared across multiple projects

**Cons:**
- Requires more initial setup
- More complex configuration
- Need to understand composite build concepts

## Best Practices

1. **Structure Organization:** Use either `buildSrc` or `build-logic` for shared build logic
2. **Path Usage:** Use fully qualified names when targeting specific subprojects
3. **Task Execution:** Understand the difference between name-based and path-based task execution
4. **Scaling:** Consider composite builds for larger, more complex projects
5. **Team Workflow:** Composite builds enable independent team development and testing
6. **Build Logic Isolation:** Keep shared build logic separate from project-specific logic
7. **Performance:** Leverage Gradle's caching and dependency management for optimal build times

## Key Takeaways

- Multi-project builds are essential for organizing large codebases into manageable modules
- Two main community standards exist: `buildSrc` (simpler) and composite builds with `build-logic` (more scalable)
- The visual diagrams show clear architectural differences between the approaches
- Project paths enable precise task targeting across the multi-project structure
- Gradle's build flow efficiently manages dependencies, caching, and task execution across subprojects
- Composite builds offer better scalability and align with Gradle's future direction
- Choose the approach based on project complexity, team structure, and long-term maintenance needs
- Both approaches support shared build logic but with different levels of isolation and flexibility
