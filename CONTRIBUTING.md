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

## Jira & Scrum Workflow

All development work must be tracked through Jira before implementation begins.

### Jira Work Item Types

#### Epic

An Epic represents a large initiative containing multiple related Stories, Tasks, and Bugs.

Examples:

* Platform Foundation & Infrastructure
* Patient Management
* Appointment Management
* Doctor Management
* Reporting

#### Story

A Story represents user or business functionality that delivers value.

Use the following format:

```text
As a <user>,
I want <functionality>,
So that <business value>.
```

Every Story must contain clear, specific, and testable Acceptance Criteria.

#### Task

A Task represents technical, infrastructure, configuration, documentation, or other development work that is not directly user-facing.

Examples:

* Configure project infrastructure
* Update development documentation
* Configure CI/CD
* Configure database infrastructure

#### Bug

A Bug represents a defect in existing functionality.

A Bug should include:

* Description of the problem
* Steps to reproduce
* Expected behavior
* Actual behavior
* Environment details
* Relevant logs or screenshots when applicable

### Epic Association

Stories, Tasks, and Bugs should be associated with the appropriate Epic so that related work can be tracked at the initiative level.

### Sprint Workflow

BookYourDoctor follows a Scrum-style Sprint workflow.

1. Create and refine work items in the Jira backlog.
2. Associate work items with the appropriate Epic.
3. Define Acceptance Criteria.
4. Prioritize the backlog.
5. During Sprint Planning, select work for the Sprint.
6. Define the Sprint Goal.
7. Start selected work in `To Do`.
8. Move work to `In Progress` when development begins.
9. Complete implementation and testing.
10. Perform code review.
11. Merge approved changes into `develop`.
12. Move the Jira work item to `Done` only after the Definition of Done is satisfied.

Standard workflow:

```text
Backlog
   ↓
Sprint
   ↓
To Do
   ↓
In Progress
   ↓
Code Review
   ↓
Testing
   ↓
Done
```

### Story Acceptance Criteria

Every Story must contain clear, specific, measurable, and testable Acceptance Criteria.

Where appropriate, use the following structure:

```text
Given <initial condition>
When <action is performed>
Then <expected result>
```

Acceptance Criteria define what must be true for the Story to be considered functionally complete.

### Jira → GitHub Traceability

Every development change must be traceable from Jira to GitHub.

The standard flow is:

```text
Jira Work Item
      ↓
Sprint
      ↓
GitHub Branch
      ↓
Commit
      ↓
Pull Request
      ↓
Code Review
      ↓
Testing
      ↓
Merge
      ↓
Jira Done
```

### Branch Naming

GitHub branches must include the Jira ticket ID.

Feature:

```text
feature/<ticket-id>-<short-description>
```

Bug fix:

```text
bugfix/<ticket-id>-<short-description>
```

Example:

```text
feature/SCRUM-14-jira-workflow
```

### Commit Naming

Commits should reference the Jira ticket ID.

Format:

```text
<ticket-id>: <short-description>
```

Example:

```text
SCRUM-14: Establish Jira development workflow
```

### Pull Request and Jira Linking

Every Pull Request must reference the corresponding Jira work item.

The Pull Request should include:

* Jira ticket reference
* Summary of changes
* Testing performed
* Relevant implementation notes
* Screenshots or evidence when applicable

The Pull Request should follow:

```text
feature/<ticket-id> → develop
```

After approval and successful checks:

```text
Pull Request → Code Review → Merge → develop
```

### Definition of Done

A Jira work item is considered Done only when:

* [ ] Requirements are implemented.
* [ ] Acceptance Criteria are satisfied.
* [ ] Code follows project standards.
* [ ] Required tests are added or updated.
* [ ] Existing tests pass.
* [ ] No known blocking defects remain.
* [ ] Pull Request has been reviewed.
* [ ] Changes are merged into `develop`.
* [ ] Required documentation is updated.
* [ ] Jira work item is updated.
* [ ] Work is ready for integration or release.

The Definition of Done applies to Stories, Tasks, and Bugs as appropriate.

### Jira/GitHub Traceability Rule

The Jira ticket, branch, commits, and Pull Request should use the same ticket identifier whenever possible.

Example:

```text
SCRUM-14
    ↓
feature/SCRUM-14-jira-workflow
    ↓
SCRUM-14: Establish Jira development workflow
    ↓
Pull Request: SCRUM-14 — Establish Jira workflow
    ↓
develop
```


**## Development Workflow**

Our Git workflow follows:

feature branch → develop → main

**### 1. Start From Develop**

Always update the local develop branch before starting new work:

```bash

git switch develop

git pull origin develop

```

**### 2. Create a Feature Branch**

Create a feature branch from the updated `develop` branch.

Use the following naming convention:

```bash

git switch -c feature/<ticket-id>-<short-description>

```

Example:

```bash

git switch -c feature/BD-2-branch-protection

```

All development work must be performed on a feature branch. Do not make direct changes on `main` or `develop`.

**### 3. Implement the Changes**

Make the required changes according to the Jira ticket and its acceptance criteria.

Before committing:

- Review all modified files

- Remove unnecessary changes

- Do not commit IDE-specific files or generated files

- Follow the project's coding standards

- Update documentation when required

- Add or update tests for the changes

Check the working tree:

```bash

git status

```

Review the changes:

```bash

git diff

```

**### 4. Run Tests**

Run the appropriate tests before creating a commit.

For Maven-based Spring Boot services:

```bash

mvn clean test

```

Make sure all tests pass before creating a commit.

**### 5. Commit the Changes**

Stage only the files related to the Jira ticket:

```bash

git add <files>

```

Review the staged changes:

```bash

git diff --cached

```

Create a commit using the Jira ticket ID:

```bash

git commit -m "BD-<ticket-id>: <short description>"

```

Example:

```bash

git commit -m "BD-2: Configure branch protection documentation"

```

Commit messages should be:

- Clear and concise

- Associated with the Jira ticket

- Descriptive of the change

- Limited to changes belonging to the current ticket

**### 6. Push the Feature Branch**

Push the feature branch to GitHub:

```bash

git push -u origin feature/<ticket-id>-<short-description>

```

Example:

```bash

git push -u origin feature/BD-2-branch-protection

```

**### 7. Create a Pull Request**

Create a Pull Request on GitHub:

feature/<ticket-id>-<short-description> → develop

The Pull Request should include:

- Jira ticket reference

- Summary of the changes

- Testing performed

- Relevant implementation notes

- Screenshots or other evidence when applicable

Do not merge the Pull Request immediately. The changes should go through code review first.

**### 8. Code Review**

Review the Pull Request for:

- Correctness

- Code quality

- Maintainability

- Security

- Test coverage

- Naming and project conventions

- Unnecessary or unrelated changes

Address all review comments before merging.

**### 9. Merge Into Develop**

Once the Pull Request is approved and all required checks pass, merge the feature branch into `develop`.

The normal flow is:

feature branch → Pull Request → Code Review → develop

Feature branches must not be merged directly into `main`.

**### 10. Release From Develop to Main**

When a release is ready, promote the changes from `develop` to `main` through a Pull Request.

The release flow is:

develop → Pull Request → Code Review → main

The `main` branch represents stable, release-ready code.

**### 11. Keep Branches Up to Date**

Before starting new work, always synchronize the local `develop` branch:

```bash

git switch develop

git pull origin develop

```

Then create a new feature branch:

```bash

git switch -c feature/<ticket-id>-<short-description>

```

Do not reuse old feature branches for unrelated Jira tickets.

**### 12. Branch Rules**

The following rules apply to the repository:

- Do not commit directly to `main`

- Do not commit directly to `develop`

- All development work must happen on feature branches

- Feature branches must be created from `develop`

- Changes must be merged through Pull Requests

- Pull Requests must be reviewed before merging

- Every commit should reference the relevant Jira ticket

- Keep Pull Requests focused on a single Jira ticket whenever possible

- Do not include unrelated changes in a Pull Request

- `main` must contain only stable, release-ready code

**### Development Flow Summary**

```

Jira Ticket

```
↓
```

Update develop

```
↓
```

Create feature branch

```
↓
```

Implement changes

```
↓
```

Run tests

```
↓
```

Commit changes

```
↓
```

Push feature branch

```
↓
```

Create Pull Request

```
↓
```

Code Review

```
↓
```

Merge into develop

```
↓
```

Release Pull Request

```
↓
```

Merge into main

```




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
   git rebase origin/develop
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
