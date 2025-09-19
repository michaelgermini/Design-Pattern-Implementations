# Data Transfer Object Pattern

## Overview

The **Data Transfer Object (DTO) Pattern** is used to transfer data between software application subsystems. DTOs are simple objects that do not contain any business logic but act as containers for transporting data between layers.

## Intent

- Transfer data between application layers
- Reduce the number of method calls
- Encapsulate data in a serializable format
- Improve performance by reducing network overhead
- Provide a consistent data format for APIs

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│  Client     │───▶│   Service       │───▶│   DTO      │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │  Assembler      │
                    └─────────────────┘
```

## Participants

- **DTO**: Simple object containing data fields
- **Assembler**: Converts between domain objects and DTOs
- **Client**: Uses DTOs to transfer data
- **Service**: Processes DTOs

## Implementation

### Basic DTO Implementation

```java
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Default constructor (required for serialization)
    public UserDTO() {}
    
    // Constructor for creating DTO from domain object
    public UserDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.dateOfBirth = user.getDateOfBirth();
        this.active = user.isActive();
        this.createdAt = user.getCreatedAt();
        this.updatedAt = user.getUpdatedAt();
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    // Utility methods
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public int getAge() {
        if (dateOfBirth == null) return 0;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
    
    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", active=" + active +
                '}';
    }
}
```

### Assembler Pattern

```java
public class UserAssembler {
    
    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        return new UserDTO(user);
    }
    
    public static List<UserDTO> toDTOList(List<User> users) {
        if (users == null) {
            return new ArrayList<>();
        }
        return users.stream()
                   .map(UserAssembler::toDTO)
                   .collect(Collectors.toList());
    }
    
    public static User fromDTO(UserDTO dto) {
        if (dto == null) {
            return null;
        }
        
        User user = new User(dto.getUsername(), dto.getEmail());
        user.setId(dto.getId());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setActive(dto.isActive());
        user.setCreatedAt(dto.getCreatedAt());
        user.setUpdatedAt(dto.getUpdatedAt());
        
        return user;
    }
    
    public static List<User> fromDTOList(List<UserDTO> dtos) {
        if (dtos == null) {
            return new ArrayList<>();
        }
        return dtos.stream()
                  .map(UserAssembler::fromDTO)
                  .collect(Collectors.toList());
    }
}
```

### Service Layer with DTOs

```java
public interface UserService {
    UserDTO createUser(CreateUserRequest request);
    UserDTO getUserById(Long id);
    UserDTO getUserByUsername(String username);
    List<UserDTO> getAllUsers();
    List<UserDTO> getActiveUsers();
    UserDTO updateUser(Long id, UpdateUserRequest request);
    void deleteUser(Long id);
    List<UserDTO> searchUsers(UserSearchCriteria criteria);
}

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public UserDTO createUser(CreateUserRequest request) {
        // Validate request
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists");
        }
        
        // Create user
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getUsername(), request.getEmail());
        user.setPassword(encodedPassword);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setActive(true);
        
        User savedUser = userRepository.save(user);
        return UserAssembler.toDTO(savedUser);
    }
    
    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new UserNotFoundException("User not found: " + id);
        }
        return UserAssembler.toDTO(user);
    }
    
    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        return UserAssembler.toDTOList(users);
    }
    
    @Override
    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new UserNotFoundException("User not found: " + id);
        }
        
        // Update fields
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getDateOfBirth() != null) {
            user.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);
        return UserAssembler.toDTO(savedUser);
    }
    
    @Override
    public List<UserDTO> searchUsers(UserSearchCriteria criteria) {
        Specification<User> spec = UserSpecifications.createSpecification(criteria);
        List<User> users = userRepository.findBySpecification(spec);
        return UserAssembler.toDTOList(users);
    }
}
```

## Use Cases

### 1. REST API Response DTOs

```java
public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private int age;
    private boolean active;
    private String status;
    private LocalDateTime createdAt;
    
    public UserResponseDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.fullName = user.getFirstName() + " " + user.getLastName();
        this.age = user.getDateOfBirth() != null ? 
            Period.between(user.getDateOfBirth(), LocalDate.now()).getYears() : 0;
        this.active = user.isActive();
        this.status = user.isActive() ? "Active" : "Inactive";
        this.createdAt = user.getCreatedAt();
    }
    
    // Getters only (immutable response)
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public int getAge() { return age; }
    public boolean isActive() { return active; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

public class UserListDTO {
    private List<UserSummaryDTO> users;
    private int totalCount;
    private int page;
    private int size;
    
    public UserListDTO(List<User> users, int page, int size, int totalCount) {
        this.users = users.stream()
                         .map(UserSummaryDTO::new)
                         .collect(Collectors.toList());
        this.totalCount = totalCount;
        this.page = page;
        this.size = size;
    }
    
    public List<UserSummaryDTO> getUsers() { return users; }
    public int getTotalCount() { return totalCount; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public int getTotalPages() { return (int) Math.ceil((double) totalCount / size); }
}

public class UserSummaryDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private boolean active;
    
    public UserSummaryDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.fullName = user.getFirstName() + " " + user.getLastName();
        this.active = user.isActive();
    }
    
    // Getters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public boolean isActive() { return active; }
}

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(new UserResponseDTO(UserAssembler.fromDTO(user)));
    }
    
    @GetMapping
    public ResponseEntity<UserListDTO> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<UserDTO> users = userService.getAllUsers();
        int totalCount = users.size();
        
        // Simple pagination (in real app, this would be done in the repository)
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, users.size());
        List<UserDTO> pageUsers = users.subList(fromIndex, toIndex);
        
        List<User> domainUsers = UserAssembler.fromDTOList(pageUsers);
        UserListDTO response = new UserListDTO(domainUsers, page, size, totalCount);
        
        return ResponseEntity.ok(response);
    }
}
```

### 2. Form Request DTOs

```java
public class CreateUserRequest {
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    private String username;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    
    @NotBlank(message = "First name is required")
    private String firstName;
    
    private String lastName;
    
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    // Default constructor
    public CreateUserRequest() {}
    
    // Constructor with parameters
    public CreateUserRequest(String username, String email, String password, 
                           String firstName, String lastName, LocalDate dateOfBirth) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
    }
    
    // Getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
}

public class UpdateUserRequest {
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    private String username;
    
    @Email(message = "Email should be valid")
    private String email;
    
    private String firstName;
    private String lastName;
    
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    private Boolean active;
    
    // Getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}

public class UserSearchCriteria {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Boolean active;
    private LocalDate dateOfBirthFrom;
    private LocalDate dateOfBirthTo;
    
    // Getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    
    public LocalDate getDateOfBirthFrom() { return dateOfBirthFrom; }
    public void setDateOfBirthFrom(LocalDate dateOfBirthFrom) { this.dateOfBirthFrom = dateOfBirthFrom; }
    
    public LocalDate getDateOfBirthTo() { return dateOfBirthTo; }
    public void setDateOfBirthTo(LocalDate dateOfBirthTo) { this.dateOfBirthTo = dateOfBirthTo; }
    
    public boolean hasCriteria() {
        return username != null || email != null || firstName != null || 
               lastName != null || active != null || 
               dateOfBirthFrom != null || dateOfBirthTo != null;
    }
}
```

### 3. Data Transfer Between Layers

```java
public class OrderDTO {
    private Long id;
    private Long customerId;
    private String customerName;
    private List<OrderItemDTO> items;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal shipping;
    private BigDecimal total;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public OrderDTO(Order order) {
        this.id = order.getId();
        this.customerId = order.getCustomer().getId();
        this.customerName = order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName();
        this.items = order.getItems().stream()
                         .map(OrderItemDTO::new)
                         .collect(Collectors.toList());
        this.subtotal = order.getSubtotal();
        this.tax = order.getTax();
        this.shipping = order.getShipping();
        this.total = order.getTotal();
        this.status = order.getStatus();
        this.createdAt = order.getCreatedAt();
        this.updatedAt = order.getUpdatedAt();
    }
    
    // Getters
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public List<OrderItemDTO> getItems() { return items; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTax() { return tax; }
    public BigDecimal getShipping() { return shipping; }
    public BigDecimal getTotal() { return total; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

public class OrderItemDTO {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    
    public OrderItemDTO(OrderItem item) {
        this.productId = item.getProduct().getId();
        this.productName = item.getProduct().getName();
        this.quantity = item.getQuantity();
        this.unitPrice = item.getUnitPrice();
        this.totalPrice = item.getTotalPrice();
    }
    
    // Getters
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalPrice() { return totalPrice; }
}

public class OrderAssembler {
    public static OrderDTO toDTO(Order order) {
        return new OrderDTO(order);
    }
    
    public static List<OrderDTO> toDTOList(List<Order> orders) {
        return orders.stream()
                    .map(OrderAssembler::toDTO)
                    .collect(Collectors.toList());
    }
    
    public static Order fromDTO(OrderDTO dto, Customer customer, List<Product> products) {
        Order order = new Order(customer);
        order.setId(dto.getId());
        
        // Create order items
        for (OrderItemDTO itemDTO : dto.getItems()) {
            Product product = products.stream()
                                    .filter(p -> p.getId().equals(itemDTO.getProductId()))
                                    .findFirst()
                                    .orElseThrow(() -> new IllegalArgumentException(
                                        "Product not found: " + itemDTO.getProductId()));
            
            OrderItem item = new OrderItem(order, product, itemDTO.getQuantity());
            order.addItem(item);
        }
        
        order.setStatus(dto.getStatus());
        order.setCreatedAt(dto.getCreatedAt());
        order.setUpdatedAt(dto.getUpdatedAt());
        
        return order;
    }
}
```

## Advanced Features

### 1. DTO with Validation

```java
public class ValidatedUserDTO {
    @NotNull
    private Long id;
    
    @NotBlank
    @Size(min = 3, max = 20)
    private String username;
    
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    private String firstName;
    
    private String lastName;
    
    @Past
    private LocalDate dateOfBirth;
    
    private boolean active;
    
    @NotNull
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Constructor for validation
    public ValidatedUserDTO() {}
    
    public ValidatedUserDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.dateOfBirth = user.getDateOfBirth();
        this.active = user.isActive();
        this.createdAt = user.getCreatedAt();
        this.updatedAt = user.getUpdatedAt();
    }
    
    // Validation method
    public void validate() throws ValidationException {
        List<String> errors = new ArrayList<>();
        
        if (id == null) {
            errors.add("ID is required");
        }
        
        if (username == null || username.trim().isEmpty()) {
            errors.add("Username is required");
        } else if (username.length() < 3 || username.length() > 20) {
            errors.add("Username must be between 3 and 20 characters");
        }
        
        if (email == null || email.trim().isEmpty()) {
            errors.add("Email is required");
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errors.add("Invalid email format");
        }
        
        if (firstName == null || firstName.trim().isEmpty()) {
            errors.add("First name is required");
        }
        
        if (dateOfBirth != null && dateOfBirth.isAfter(LocalDate.now())) {
            errors.add("Date of birth cannot be in the future");
        }
        
        if (createdAt == null) {
            errors.add("Created date is required");
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation failed: " + String.join(", ", errors));
        }
    }
    
    // Getters and setters with validation
    public void setUsername(String username) {
        if (username != null && (username.length() < 3 || username.length() > 20)) {
            throw new IllegalArgumentException("Username must be between 3 and 20 characters");
        }
        this.username = username;
    }
    
    // Other getters and setters...
}

public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
```

### 2. DTO with Builder Pattern

```java
public class UserDTOBuilder {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public UserDTOBuilder id(Long id) {
        this.id = id;
        return this;
    }
    
    public UserDTOBuilder username(String username) {
        this.username = username;
        return this;
    }
    
    public UserDTOBuilder email(String email) {
        this.email = email;
        return this;
    }
    
    public UserDTOBuilder firstName(String firstName) {
        this.firstName = firstName;
        return this;
    }
    
    public UserDTOBuilder lastName(String lastName) {
        this.lastName = lastName;
        return this;
    }
    
    public UserDTOBuilder dateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
        return this;
    }
    
    public UserDTOBuilder active(boolean active) {
        this.active = active;
        return this;
    }
    
    public UserDTOBuilder createdAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }
    
    public UserDTOBuilder updatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }
    
    public UserDTO build() {
        UserDTO dto = new UserDTO();
        dto.setId(id);
        dto.setUsername(username);
        dto.setEmail(email);
        dto.setFirstName(firstName);
        dto.setLastName(lastName);
        dto.setDateOfBirth(dateOfBirth);
        dto.setActive(active);
        dto.setCreatedAt(createdAt);
        dto.setUpdatedAt(updatedAt);
        return dto;
    }
    
    public static UserDTOBuilder from(User user) {
        return new UserDTOBuilder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .dateOfBirth(user.getDateOfBirth())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt());
    }
}
```

### 3. Generic DTO Assembler

```java
public interface DTOAssembler<T, D> {
    D toDTO(T entity);
    T fromDTO(D dto);
    List<D> toDTOList(List<T> entities);
    List<T> fromDTOList(List<D> dtos);
}

public abstract class AbstractDTOAssembler<T, D> implements DTOAssembler<T, D> {
    protected final Class<T> entityClass;
    protected final Class<D> dtoClass;
    
    protected AbstractDTOAssembler(Class<T> entityClass, Class<D> dtoClass) {
        this.entityClass = entityClass;
        this.dtoClass = dtoClass;
    }
    
    @Override
    public List<D> toDTOList(List<T> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }
        return entities.stream()
                      .map(this::toDTO)
                      .collect(Collectors.toList());
    }
    
    @Override
    public List<T> fromDTOList(List<D> dtos) {
        if (dtos == null) {
            return new ArrayList<>();
        }
        return dtos.stream()
                  .map(this::fromDTO)
                  .collect(Collectors.toList());
    }
}

public class GenericDTOAssembler extends AbstractDTOAssembler<User, UserDTO> {
    
    public GenericDTOAssembler() {
        super(User.class, UserDTO.class);
    }
    
    @Override
    public UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        return new UserDTO(user);
    }
    
    @Override
    public User fromDTO(UserDTO dto) {
        if (dto == null) {
            return null;
        }
        return UserAssembler.fromDTO(dto);
    }
}

public class DTOAssemblerFactory {
    private static final Map<String, DTOAssembler<?, ?>> assemblers = new HashMap<>();
    
    static {
        assemblers.put("User", new GenericDTOAssembler());
        // Add other assemblers as needed
    }
    
    @SuppressWarnings("unchecked")
    public static <T, D> DTOAssembler<T, D> getAssembler(Class<T> entityClass, Class<D> dtoClass) {
        String key = entityClass.getSimpleName();
        DTOAssembler<?, ?> assembler = assemblers.get(key);
        
        if (assembler == null) {
            throw new IllegalArgumentException("No assembler found for: " + key);
        }
        
        return (DTOAssembler<T, D>) assembler;
    }
}
```

## Benefits

1. **Performance**: Reduces method calls and network overhead
2. **Encapsulation**: Hides internal data structures
3. **Versioning**: Allows API evolution without breaking changes
4. **Security**: Can exclude sensitive data from DTOs
5. **Flexibility**: Can transform data for different consumers
6. **Testability**: Easier to test with simple data objects

## Drawbacks

1. **Duplication**: Can lead to code duplication between domain objects and DTOs
2. **Maintenance**: Need to maintain both domain objects and DTOs
3. **Complexity**: Mapping logic can become complex
4. **Synchronization**: Changes in domain objects require DTO updates

## Related Patterns

- **Assembler**: Often used together for object mapping
- **Mapper**: Alternative for object-to-object mapping
- **Value Object**: DTOs are often value objects
- **Entity**: DTOs transfer data from/to entities

## Best Practices

1. **Keep DTOs Simple**: DTOs should not contain business logic
2. **Use Appropriate Constructors**: Provide constructors for common use cases
3. **Document Purpose**: Clearly document the purpose of each DTO
4. **Version DTOs**: Consider versioning for API stability
5. **Validate Input DTOs**: Always validate incoming DTOs

## Example: Complete E-commerce System

```java
public class EcommerceDTOExample {
    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    
    public EcommerceDTOExample(UserService userService, ProductService productService, 
                             OrderService orderService) {
        this.userService = userService;
        this.productService = productService;
        this.orderService = orderService;
    }
    
    public UserResponseDTO registerUser(CreateUserRequest request) {
        UserDTO userDTO = userService.createUser(request);
        User user = UserAssembler.fromDTO(userDTO);
        return new UserResponseDTO(user);
    }
    
    public UserListDTO getUsers(int page, int size) {
        List<UserDTO> users = userService.getAllUsers();
        
        // Simple pagination
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, users.size());
        List<UserDTO> pageUsers = users.subList(fromIndex, toIndex);
        
        List<User> domainUsers = UserAssembler.fromDTOList(pageUsers);
        return new UserListDTO(domainUsers, page, size, users.size());
    }
    
    public List<ProductSummaryDTO> searchProducts(String keyword, String category) {
        List<ProductDTO> products = productService.searchProducts(keyword, category);
        return products.stream()
                      .map(ProductSummaryDTO::new)
                      .collect(Collectors.toList());
    }
    
    public OrderDTO placeOrder(Long userId, List<OrderItemRequest> items) {
        OrderDTO orderDTO = orderService.createOrder(userId, items);
        // Convert to domain object for additional processing if needed
        return orderDTO;
    }
    
    public List<OrderDTO> getUserOrders(Long userId) {
        return orderService.getUserOrders(userId);
    }
    
    // REST Controller integration
    @PostMapping("/users")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponseDTO response = registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/users")
    public ResponseEntity<UserListDTO> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UserListDTO response = getUsers(page, size);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/products/search")
    public ResponseEntity<List<ProductSummaryDTO>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(required = false) String category) {
        List<ProductSummaryDTO> results = searchProducts(keyword, category);
        return ResponseEntity.ok(results);
    }
    
    @PostMapping("/orders")
    public ResponseEntity<OrderDTO> createOrder(
            @RequestParam Long userId,
            @Valid @RequestBody List<OrderItemRequest> items) {
        OrderDTO order = placeOrder(userId, items);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}

public class OrderItemRequest {
    @NotNull
    private Long productId;
    
    @Min(1)
    private int quantity;
    
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal unitPrice;
    
    // Constructors, getters, setters
    public OrderItemRequest() {}
    
    public OrderItemRequest(Long productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
    
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
```

## Conclusion

The Data Transfer Object Pattern is essential for creating clean APIs and efficient data transfer between application layers. It provides a way to encapsulate data in a format suitable for transportation, while keeping the concerns of data representation separate from business logic. DTOs are particularly valuable in distributed systems and layered architectures where data needs to be transferred efficiently between different parts of the system.
