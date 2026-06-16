# Development Guidelines & Standards

## Code Standards

### Java Version & Compliance
- **Target**: Java 17 (LTS)
- **Source**: UTF-8 encoding
- **Line Length**: 120 characters (soft limit)
- **Indentation**: 4 spaces

### Naming Conventions

#### Classes
```java
// Controllers
UserController
AuthenticationController

// Services
UserService
UserServiceImpl

// Repositories
UserRepository

// Entities
User
Appointment
Report

// DTOs
UserDto
CreateUserRequestDto
JwtResponseDto

// Exceptions
ResourceNotFoundException
DuplicateResourceException

// Utilities/Helpers
JwtTokenProvider
CustomUserDetailsService
```

#### Methods
```java
// Getters/Finders
getUser()
findByEmail()
getAllUsers()

// Setters/Creators
setUser()
createUser()

// Updaters
updateUser()

// Deleters
deleteUser()
removeUser()

// Validators
isValid()
validateToken()

// Checkers
existsByEmail()
hasPermission()
```

#### Variables
```java
// Instance variables: camelCase
private Long userId;
private String firstName;

// Constants: UPPER_CASE
private static final String AUTHORIZATION_HEADER = "Authorization";
private static final int TOKEN_EXPIRATION_HOURS = 24;

// Local variables: camelCase
String userEmail = user.getEmail();
```

### Logging Standards

Use SLF4J with Lombok's `@Slf4j`:

```java
@Service
@Slf4j
public class UserServiceImpl implements UserService {
    
    @Override
    public UserDto getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);
        try {
            return userRepository.findById(id)
                    .map(this::mapToDto)
                    .orElseThrow(() -> {
                        log.warn("User not found with ID: {}", id);
                        return new ResourceNotFoundException("User not found");
                    });
        } catch (Exception e) {
            log.error("Error fetching user with ID: {}", id, e);
            throw e;
        }
    }
}
```

### Error Handling

```java
// Use specific exceptions
@GetMapping("/{id}")
public ResponseEntity<UserDto> getUser(@PathVariable Long id) {
    return ResponseEntity.ok(userService.getUserById(id));
}

// Let GlobalExceptionHandler handle conversion to HTTP response
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ErrorResponse> handleResourceNotFound(
        ResourceNotFoundException ex, WebRequest request) {
    ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.NOT_FOUND.value())
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
}
```

### Annotation Usage

#### Lombok Annotations
```java
@Entity
@Data                    // Combines @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor
@NoArgsConstructor       // Generate no-arg constructor
@AllArgsConstructor      // Generate constructor with all fields
@Builder                 // Builder pattern
@Slf4j                   // SLF4J logger
public class User {
    // Class implementation
}
```

#### Spring Annotations
```java
@SpringBootApplication  // Main application class
@EnableDiscoveryClient  // Enable Eureka client
@EnableFeignClients     // Enable Feign clients

@Configuration          // Configuration class
@EnableWebSecurity      // Security configuration
@EnableMethodSecurity   // Method-level security

@RestController         // REST controller
@RequestMapping         // Path mapping
@GetMapping             // GET endpoint
@PostMapping            // POST endpoint
@PutMapping             // PUT endpoint
@DeleteMapping          // DELETE endpoint

@Service                // Service layer
@Repository             // Repository layer
@Component              // General component

@Transactional          // Transaction management
@PreAuthorize           // Method-level authorization
@Valid                  // Bean validation
```

### Comments

Write comments only for non-obvious "why":

```java
// GOOD: Explains non-obvious logic
@Override
public AppointmentDto cancelAppointment(Long id) {
    // Cancel only if within 24 hours of appointment to comply with business rule
    Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    
    if (ChronoUnit.HOURS.between(LocalDateTime.now(), appointment.getAppointmentDateTime()) < 24) {
        throw new IllegalStateException("Cannot cancel within 24 hours");
    }
    
    appointment.setStatus(AppointmentStatus.CANCELLED);
    return mapToDto(appointmentRepository.save(appointment));
}

// BAD: Comment explains what code obviously does
// Set the appointment status to cancelled
appointment.setStatus(AppointmentStatus.CANCELLED);
```

## Dependency Injection

Prefer constructor injection with Lombok:

```java
@Service
@RequiredArgsConstructor  // Generates constructor from final fields
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    // Constructor is auto-generated by Lombok
    
    @Override
    public UserDto createUser(CreateUserRequestDto requestDto) {
        User user = User.builder()
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .phone(requestDto.getPhone())
                .build();
        
        return mapToDto(userRepository.save(user));
    }
}
```

## Transaction Management

Use class-level `@Transactional` for default behavior:

```java
@Service
@Transactional  // All methods are transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDto updateUser(Long id, CreateUserRequestDto requestDto) {
        // Transaction is managed automatically
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.setFirstName(requestDto.getFirstName());
        user.setLastName(requestDto.getLastName());
        // Changes are automatically persisted when method exits
        return mapToDto(userRepository.save(user));
    }
    
    @Override
    @Transactional(readOnly = true)  // Read-only transaction for performance
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .toList();
    }
}
```

## REST API Guidelines

### Request Validation

```java
@PostMapping
public ResponseEntity<UserDto> createUser(
        @Valid @RequestBody CreateUserRequestDto requestDto) {
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(userService.createUser(requestDto));
}
```

### DTO Validation Annotations

```java
@Data
public class CreateUserRequestDto {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
    
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50)
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50)
    private String lastName;
    
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\d{3}-\\d{3}-\\d{4}$", message = "Phone format: XXX-XXX-XXXX")
    private String phone;
}
```

### HTTP Status Codes

```java
// 200 OK
ResponseEntity.ok(userDto)

// 201 Created
ResponseEntity.status(HttpStatus.CREATED).body(userDto)

// 204 No Content
ResponseEntity.noContent().build()

// 400 Bad Request
ResponseEntity.badRequest().body(errorResponse)

// 401 Unauthorized
ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse)

// 403 Forbidden
ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse)

// 404 Not Found
ResponseEntity.notFound().build()

// 409 Conflict
ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse)

// 500 Internal Server Error
ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
```

## Query Methods in Repositories

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Simple queries
    Optional<User> findByEmail(String email);
    
    // Boolean queries
    boolean existsByEmail(String email);
    
    // Multiple conditions
    List<User> findByRoleAndIsActiveTrue(UserRole role);
    
    // Date range queries
    List<User> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
```

## Security Best Practices

### Password Encoding
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);  // Strength factor 12
}
```

### JWT Token Structure
```java
public String generateToken(Authentication authentication) {
    long now = System.currentTimeMillis();
    long expiryTime = now + jwtExpirationMs;
    
    return Jwts.builder()
            .setSubject(authentication.getName())
            .claim("roles", authentication.getAuthorities())
            .setIssuedAt(new Date(now))
            .setExpiration(new Date(expiryTime))
            .signWith(getSigningKey(), SignatureAlgorithm.HS512)
            .compact();
}
```

### Authorization Annotations
```java
@GetMapping("/{id}")
@PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")  // Role-based
public ResponseEntity<UserDto> getUser(@PathVariable Long id) {
    return ResponseEntity.ok(userService.getUserById(id));
}

@DeleteMapping("/{id}")
@PreAuthorize("hasRole('ADMIN')")  // Admin only
public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
}
```

## Testing Standards

### Unit Tests
```java
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private UserServiceImpl userService;
    
    @Test
    void testGetUserById_Success() {
        // Arrange
        Long userId = 1L;
        User user = User.builder()
                .id(userId)
                .email("user@example.com")
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        // Act
        UserDto result = userService.getUserById(userId);
        
        // Assert
        assertNotNull(result);
        assertEquals("user@example.com", result.getEmail());
        verify(userRepository, times(1)).findById(userId);
    }
}
```

### Integration Tests
```java
@SpringBootTest
@Transactional
class UserServiceIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void testCreateUserEndpoint() {
        CreateUserRequestDto request = CreateUserRequestDto.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("Test")
                .lastName("User")
                .phone("123-456-7890")
                .build();
        
        ResponseEntity<UserDto> response = restTemplate
                .postForEntity("/api/v1/users", request, UserDto.class);
        
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody().getId());
    }
}
```

## Code Organization

### Package Structure
```
com.healthcare.userservice/
├── UserServiceApplication.java
├── controller/
├── service/
├── repository/
├── entity/
├── dto/
├── security/
├── config/
└── exception/
```

### Import Organization
```java
// Standard Java imports first
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Then javax/jakarta imports
import jakarta.persistence.*;
import jakarta.validation.Valid;

// Then third-party imports
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Then project imports
import com.healthcare.userservice.entity.User;
import com.healthcare.userservice.repository.UserRepository;
```

## Common Patterns

### Entity Lifecycle
```java
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Service Layer Pattern
```java
public interface UserService {
    // Operations
    UserDto createUser(CreateUserRequestDto requestDto);
    UserDto getUserById(Long id);
    UserDto updateUser(Long id, CreateUserRequestDto requestDto);
    void deleteUser(Long id);
}

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    // Implementation
}
```

## Git Commit Messages

```
Format: <type>(<scope>): <subject>

Types:
- feat: New feature
- fix: Bug fix
- docs: Documentation changes
- style: Code style changes (formatting, semicolons, etc.)
- refactor: Code refactoring without feature/fix changes
- perf: Performance improvements
- test: Test additions/changes
- chore: Build process, dependencies, tooling

Example:
feat(user-service): add JWT token validation endpoint
fix(appointment-service): correct date range query filter
docs(readme): add Docker Compose setup instructions
```

## Performance Considerations

### Database Queries
- Use specific column projections
- Implement pagination for large result sets
- Add database indexes on frequently queried columns
- Use lazy loading for relationships

### Caching
- Cache frequently accessed data
- Consider Redis for distributed caching
- Implement cache invalidation strategy

### Async Operations
- Use async methods for long-running operations
- Implement message queues for notifications
- Consider scheduled tasks for batch operations

## Security Checklist

- [ ] Validate all user inputs
- [ ] Use HTTPS in production
- [ ] Store sensitive data encrypted
- [ ] Implement rate limiting
- [ ] Use strong JWT secrets (256+ bits)
- [ ] Implement CORS properly
- [ ] Log security events
- [ ] Regular security audits
- [ ] Keep dependencies updated
- [ ] Implement audit trails
