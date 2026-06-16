# Contributing to Healthcare Platform

Thank you for your interest in contributing to the Healthcare Platform! We're excited to have you on board. This document provides guidelines and instructions for contributing.

## Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Report issues responsibly
- Foster a welcoming environment

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0
- Git

### Setup Development Environment

1. **Fork the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/healthcare-platform.git
   cd healthcare-platform
   ```

2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run locally**
   ```bash
   # User Service
   mvn -pl user-service spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
   
   # In another terminal - Appointment Service
   mvn -pl appointment-service spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
   
   # In another terminal - Report Service
   mvn -pl report-service spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
   ```

## Development Workflow

### 1. Create Feature Branch
```bash
git checkout -b feature/your-feature-name
# or for bug fixes:
git checkout -b bugfix/issue-description
```

### 2. Make Changes
- Follow the existing code style
- Write clean, readable code
- Add validation for user inputs
- Include proper logging
- Add Javadoc for public methods

### 3. Commit Guidelines

**Commit Message Format:**
```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat:` A new feature
- `fix:` A bug fix
- `docs:` Documentation changes
- `style:` Code style changes (formatting, semicolons, etc.)
- `refactor:` Code refactoring without behavior change
- `perf:` Performance improvements
- `test:` Adding or updating tests
- `chore:` Build, dependency updates, etc.

**Example:**
```
feat(user-service): add email verification endpoint

Add endpoint to verify user email addresses during registration.
Implements verification token logic with expiration.

Closes #123
```

### 4. Push and Create Pull Request
```bash
git push origin feature/your-feature-name
```

Then create a Pull Request on GitHub with a clear description.

## Code Style Guidelines

### Java Conventions
- **Naming:** CamelCase for classes, camelCase for variables
- **Constants:** UPPER_SNAKE_CASE
- **Packages:** `com.healthcare.service.component`
- **Line Length:** Max 100 characters
- **Indentation:** 4 spaces

### Class Naming
- Controllers: `*Controller`
- Services: `*Service`, `*ServiceImpl`
- Repositories: `*Repository`
- Entities: `*Entity` (or just entity name)
- DTOs: `*Dto`, `*RequestDto`, `*ResponseDto`
- Exceptions: `*Exception`
- Config: `*Config`

### Lombok Usage
```java
@Data                    // Getter/Setter
@NoArgsConstructor       // No-arg constructor
@AllArgsConstructor      // All-arg constructor
@Builder                 // Builder pattern
@RequiredArgsConstructor // Constructor with final fields
@Slf4j                   // Logger
@Component/@Service      // Dependency injection
```

### Validation
```java
@NotNull(message = "Field is required")
@NotBlank(message = "Field cannot be blank")
@Email(message = "Invalid email format")
@Size(min = 6, max = 20, message = "Invalid size")
@Pattern(regexp = "...", message = "Invalid format")
@Positive(message = "Must be positive")
```

### Exception Handling
```java
try {
    // operation
} catch (SpecificException e) {
    log.error("Error message", e);
    throw new CustomException("User-friendly message", e);
}
```

### Logging
```java
@Slf4j
public class MyClass {
    public void method() {
        log.debug("Debug message: {}", variable);
        log.info("Info message");
        log.warn("Warning message");
        log.error("Error message", exception);
    }
}
```

## Pull Request Process

1. **Update your branch** with latest main
   ```bash
   git fetch origin
   git rebase origin/main
   ```

2. **Ensure builds pass**
   ```bash
   mvn clean verify
   ```

3. **Write descriptive PR description**
   - What problem does this solve?
   - How does it solve it?
   - Testing performed
   - Any breaking changes?

4. **PR checklist:**
   - [ ] Code follows style guidelines
   - [ ] Self-review of code completed
   - [ ] Comments added for complex logic
   - [ ] Documentation updated
   - [ ] No new warnings generated
   - [ ] Tests added/updated
   - [ ] All tests passing locally

5. **Respond to review feedback**
   - Address comments
   - Push additional commits (don't force push if under review)
   - Re-request review after changes

## Architecture & Patterns

### Project Structure
Each microservice follows this structure:
```
service/
├── controller/          # REST endpoints
├── service/
│   └── impl/           # Business logic
├── repository/         # Data access
├── entity/             # JPA entities
├── dto/                # Data transfer objects
├── security/           # Auth, filters
├── config/             # Spring config
├── exception/          # Exception handling
├── client/             # Feign clients
└── resources/          # Config files
```

### Layered Architecture
```
Controller (API)
    ↓
Service (Business Logic)
    ↓
Repository (Data Access)
    ↓
Entity (Database)
```

### Inter-Service Communication
Use Feign clients:
```java
@FeignClient(name = "service-name", url = "${service-url}")
public interface ServiceClient {
    @GetMapping("/endpoint/{id}")
    Map<String, Object> getResource(@PathVariable Long id);
}
```

## Testing

### Write Tests For:
- Business logic (service layer)
- Data access (repository layer)
- API endpoints (controller layer)
- Exception handling
- Edge cases

### Test Naming
```java
class UserServiceTest {
    
    @Test
    void shouldCreateUser_WhenValidDataProvided() { }
    
    @Test
    void shouldThrowException_WhenEmailExists() { }
    
    @Test
    void shouldReturnUser_WhenIdProvided() { }
}
```

### Running Tests
```bash
# All tests
mvn test

# Specific test
mvn test -Dtest=UserServiceTest

# With coverage
mvn test jacoco:report
```

## Documentation

### Update These When Making Changes:
- README.md - if public API changes
- API_REFERENCE.md - if endpoints change
- DEVELOPMENT_GUIDELINES.md - if conventions change
- Code comments - for complex logic
- Javadoc - for public methods

### API Documentation Format
```java
/**
 * Creates a new user in the system.
 * 
 * @param requestDto the user creation request containing email, password, etc.
 * @return the created user DTO with assigned ID
 * @throws DuplicateResourceException if email already exists
 * @throws IllegalArgumentException if validation fails
 */
public UserDto createUser(CreateUserRequestDto requestDto) {
    // implementation
}
```

## Common Workflows

### Adding a New Endpoint

1. **Create DTO** (if needed)
   ```java
   @Data
   public class CreateResourceRequestDto {
       @NotBlank private String name;
       @Email private String email;
   }
   ```

2. **Add Repository Method**
   ```java
   @Repository
   public interface ResourceRepository extends JpaRepository<Resource, Long> {
       Optional<Resource> findByEmail(String email);
   }
   ```

3. **Create Service Method**
   ```java
   @Service
   public class ResourceService {
       public ResourceDto create(CreateResourceRequestDto dto) {
           // validation
           // business logic
           // persist
           // return DTO
       }
   }
   ```

4. **Add Controller Endpoint**
   ```java
   @RestController
   @RequestMapping("/api/v1/resources")
   public class ResourceController {
       @PostMapping
       public ResponseEntity<ResourceDto> create(@Valid @RequestBody CreateResourceRequestDto dto) {
           return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
       }
   }
   ```

### Fixing a Bug

1. Create branch: `git checkout -b bugfix/issue-description`
2. Reproduce the bug
3. Write test that fails (TDD approach)
4. Fix the bug
5. Verify test passes
6. Create PR with issue reference: `Fixes #123`

### Adding a Feature

1. Create branch: `git checkout -b feature/feature-name`
2. Design the feature (update documentation)
3. Implement incrementally
4. Add tests
5. Document API changes
6. Create PR

## Reporting Issues

### When Creating an Issue:
- Use clear, descriptive title
- Provide step-by-step reproduction steps
- Include environment details (OS, Java version, etc.)
- Attach error logs if applicable
- Suggest a solution if possible

### Issue Template:
```markdown
**Describe the bug**
A clear description of the bug

**Reproduction steps**
1. Start service
2. Call endpoint
3. See error

**Expected behavior**
What should happen

**Actual behavior**
What actually happens

**Environment**
- OS: [e.g., Windows 10]
- Java: [e.g., 17.0.1]
- Spring Boot: [e.g., 3.2.0]
```

## Performance Considerations

- Use pagination for list endpoints
- Add indexes on frequently queried columns
- Implement caching for frequently accessed data
- Use connection pooling (HikariCP - default)
- Profile before optimizing

## Security Best Practices

- Never commit secrets (.env files, keys)
- Validate all user inputs
- Use parameterized queries (JPA handles this)
- Follow Spring Security best practices
- Keep dependencies updated
- Use HTTPS in production
- Implement rate limiting

## Versioning

We follow [Semantic Versioning](https://semver.org/):
- MAJOR version for incompatible API changes
- MINOR version for new backward-compatible features
- PATCH version for backward-compatible bug fixes

Current version: 1.0.0

## Questions?

- Check existing documentation in `/docs`
- Search GitHub issues for similar questions
- Create a new discussion if needed

## Recognition

Contributors are recognized in:
- CONTRIBUTORS.md (once created)
- GitHub contributors page
- Release notes

Thank you for contributing! 🚀
