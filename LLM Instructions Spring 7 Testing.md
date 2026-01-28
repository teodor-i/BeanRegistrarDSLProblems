# UPDATED Instructions for Generating Spring 7 BeanRegistrar Test Project

## Context
Generate a minimal Spring Boot 7 project in Kotlin that demonstrates and tests the following BeanRegistrar issues in IntelliJ IDEA:

1. **Autowired candidates not found** - `registerBean<CoreBar>()` shows "No matching autowired candidates found"
2. **Missing navigation** - Cannot navigate to autowired bean usage locations
3. **Missing logical structure view** - Autowired places not displayed in the structure panel
4. **Missing transitive beans in diagram** - Beans registered transitively don't appear in dependency diagrams
5. **Missing transitive beans gutter icons** - No Spring gutter icons for transitively registered BeanRegistrars
6. **Missing transitive beans in structure** - Transitive beans not shown in the logical structure view

## Project Requirements

### 1. Technology Stack
- **Spring Boot**: 7.0.0 or later (must include BeanRegistrar support)
- **Kotlin**: 2.0 or later
- **Build Tool**: Gradle Kotlin DSL
- **JDK**: 21 or later

### 2. Project Structure
Create the following package structure:
```
ro.jtonic.springktdsl/
├── SpringKtDslApplication.kt (main application class)
├── CoreBeans.kt (primary BeanRegistrar with TRANSITIVE registration)
├── BusinessBeans.kt (secondary BeanRegistrar - transitively registered)
├── CoreFoo.kt (simple bean class)
├── CoreBar.kt (bean with dependency on CoreFoo)
├── CoreBaz.kt (another simple bean)
├── BusinessFoo.kt (bean class in BusinessBeans)
└── GeeProps.kt (configuration properties)
```

### 3. Code Implementation

#### SpringKtDslApplication.kt
```kotlin
package ro.jtonic.springktdsl

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SpringKtDslApplication

fun main(args: Array<String>) {
    runApplication<SpringKtDslApplication>(*args)
}
```

#### CoreBeans.kt (Primary BeanRegistrar with TRANSITIVE REGISTRATION)
```kotlin
package ro.jtonic.springktdsl

import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.core.env.getProperty
import ro.jtonic.springktdsl.BeanRegistrarDslExtensions.registerProperties

class CoreBeans : BeanRegistrarDsl({
    val geeCValue: Int = env.getProperty<Int>(key = "gee.c", default = -1)
    
    registerProperties<GeeProps>(property = "gee")
    
    // CRITICAL: This is transitive beans registration
    // BusinessBeans and all its beans should be registered through CoreBeans
    register(registrar = businessBeans)
    
    registerBean<CoreFoo>()
    
    registerBean<CoreBar>(
        name = "bar",
        prototype = true,
        lazyInit = true,
        description = "Custom description"
    ) {
        CoreBar(coreFoo = bean<CoreFoo>(), businessFoo = bean<BusinessFoo>())
    }
    
    profile("baz") {
        registerBean { CoreBaz(string = "Hello World!") }
    }
})

// Instance of BusinessBeans to be transitively registered
private val businessBeans = BusinessBeans()
```

#### BusinessBeans.kt (Secondary BeanRegistrar - Transitive)
```kotlin
package ro.jtonic.springktdsl

import org.springframework.beans.factory.BeanRegistrarDsl

internal class BusinessBeans : BeanRegistrarDsl({
    registerBean<BusinessFoo>()
})

open class BusinessFoo
```

#### CoreFoo.kt
```kotlin
package ro.jtonic.springktdsl

open class CoreFoo
```

#### CoreBar.kt
```kotlin
package ro.jtonic.springktdsl

class CoreBar(
    val coreFoo: CoreFoo,
    val businessFoo: BusinessFoo
)
```

#### CoreBaz.kt
```kotlin
package ro.jtonic.springktdsl

class CoreBaz(val string: String)
```

#### GeeProps.kt (Configuration Properties)
```kotlin
package ro.jtonic.springktdsl

data class GeeProps(
    val c: Int
)
```

#### BeanRegistrarDslExtensions.kt (Helper for registerProperties)
```kotlin
package ro.jtonic.springktdsl

import org.springframework.beans.factory.BeanRegistrarDsl

object BeanRegistrarDslExtensions {
    inline fun <reified T : Any> BeanRegistrarDsl.registerProperties(property: String) {
        // This is a placeholder - implement according to Spring 7 API
        // The actual implementation may vary based on Spring 7 BeanRegistrar API
    }
}
```

### 4. Configuration Files

#### application.properties
```properties
gee.c=42
```

#### build.gradle.kts
```kotlin
plugins {
    kotlin("jvm") version "2.0.0"
    kotlin("plugin.spring") version "2.0.0"
    id("org.springframework.boot") version "7.0.0"
    id("io.spring.dependency-management") version "1.1.6"
}

group = "ro.jtonic"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://repo.spring.io/milestone") }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
```

## Expected Issues to Verify

### Issue 1: No Autowired Candidates Found
**Location**: `CoreBeans.kt`, line with `bean<BusinessFoo>()`
**Expected Behavior**: IntelliJ should recognize that `BusinessFoo` is registered transitively through `BusinessBeans`
**Actual Behavior**: Shows "No matching autowired candidates found" error

### Issue 2: Navigation to Autowired Candidates
**Test Steps**:
1. Open `CoreBeans.kt`
2. Click on `registerBean<CoreFoo>()`
3. Try to navigate to where `CoreFoo` is autowired/used (should show usage in `CoreBar`)
   **Expected Behavior**: Should show navigation options to usage locations
   **Actual Behavior**: No navigation available

### Issue 3: Logical Structure View - Missing Autowired Places
**Test Steps**:
1. Open `CoreBeans.kt`
2. View the Structure panel (Alt+7 or View > Tool Windows > Structure)
3. Expand the `CoreBeans` class and look at beans
4. Expand `CoreFoo` bean entry
5. Look for "Autowired In" section
   **Expected Behavior**: Should show section "Autowired In" with usage in `CoreBar`
   **Actual Behavior**: "Autowired In" section shows `<empty>`

### Issue 4: Dependency Diagram - Missing Transitive Beans
**Test Steps**:
1. Open `CoreBeans.kt`
2. Right-click on the class > Diagrams > Show Diagram
3. Look for `BusinessBeans` and `BusinessFoo` in the diagram
   **Expected Behavior**: Diagram should show:
    - `BusinessBeans` (transitively registered via `register(registrar = businessBeans)`)
    - `BusinessFoo` bean (registered within `BusinessBeans`)
    - Dependencies: `CoreBar` → `BusinessFoo`
      **Actual Behavior**: `BusinessBeans` is missing from the diagram with "Missing in diagram" annotation

### Issue 5: Transitive BeanRegistrar - Missing Gutter Icons
**Test Steps**:
1. Open `CoreBeans.kt`
2. Look at the line: `register(registrar = businessBeans)`
3. Check for Spring gutter icons (green bean icon) in the left margin
   **Expected Behavior**: Should show Spring gutter icon indicating transitive bean registration
   **Actual Behavior**: No gutter icon present (labeled as "No gutter icon" in annotations)

### Issue 6: Transitive Beans in Logical Structure
**Test Steps**:
1. Open `CoreBeans.kt`
2. View Structure panel
3. Expand "Produced Beans" section
4. Look for `BusinessFoo` bean in the list
   **Expected Behavior**: `BusinessFoo` should be listed under produced beans (transitively registered through `BusinessBeans`)
   **Actual Behavior**: `BusinessFoo` is not shown in the structure (annotation: "Transitive beans registration not shown")

## Critical Implementation Notes

### MUST HAVE: Transitive Registration
The most important part is the transitive registration line in `CoreBeans.kt`:
```kotlin
register(registrar = businessBeans)
```

This line:
1. Creates a **transitive relationship** where `CoreBeans` registers `BusinessBeans`
2. Should make all beans from `BusinessBeans` (like `BusinessFoo`) available as if registered in `CoreBeans`
3. Is the core feature being tested - IntelliJ should recognize this transitive registration pattern

### Dependency Chain
The project tests this dependency chain:
- `CoreBeans` → registers `BusinessBeans` (transitive)
- `BusinessBeans` → registers `BusinessFoo`
- `CoreBar` → depends on both `CoreFoo` (direct) and `BusinessFoo` (transitive)

### Lambda-based DSL
The project uses lambda-based `BeanRegistrarDsl({...})` syntax, not class body registration.

## Testing Checklist

After generating the project, verify each issue:

- [ ] **Issue 1**: Autowired candidates error on `bean<BusinessFoo>()` in `CoreBar` registration
- [ ] **Issue 2**: Cannot navigate from `CoreFoo` registration to its usage in `CoreBar`
- [ ] **Issue 3**: Structure view shows `<empty>` for "Autowired In" sections
- [ ] **Issue 4**: Dependency diagram doesn't include transitively registered `BusinessBeans` or `BusinessFoo`
- [ ] **Issue 5**: No Spring gutter icon on `register(registrar = businessBeans)` line
- [ ] **Issue 6**: `BusinessFoo` missing from `CoreBeans` logical structure's "Produced Beans"

## Key Differences from Previous Version

1. **Added transitive registration**: `register(registrar = businessBeans)` line in `CoreBeans`
2. **Added businessBeans instance**: Private val to hold the `BusinessBeans` instance
3. **Added GeeProps**: Configuration properties class
4. **Added BeanRegistrarDslExtensions**: Helper object for `registerProperties` (may need adjustment based on actual Spring 7 API)
5. **Added geeCValue**: Property that reads from environment

## Success Criteria

The project should:
1. Compile and run successfully with Spring Boot 7
2. Demonstrate **transitive bean registration** via `register(registrar = businessBeans)`
3. Show all 6 issues listed above when opened in IntelliJ IDEA
4. Use authentic Spring 7 BeanRegistrar API
5. Have `BusinessFoo` bean accessible in `CoreBar` through transitive registration

## Output Format

Please generate:
1. Complete project structure with all files
2. Gradle build configuration
3. README.md explaining:
    - How to import and test the project
    - What transitive bean registration means
    - The specific line to examine for each issue
4. Brief description of which Spring 7 version was used