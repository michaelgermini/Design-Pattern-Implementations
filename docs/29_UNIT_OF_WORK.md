# Unit of Work Pattern

## Overview

The **Unit of Work Pattern** maintains a list of objects affected by a business transaction and coordinates the writing out of changes and the resolution of concurrency problems. It acts as a central place to track changes to entities and manage transactions.

## Intent

- Maintain a list of objects affected by a business transaction
- Coordinate the writing of changes to the database
- Resolve concurrency problems
- Provide transaction boundaries
- Enable atomic operations across multiple repositories

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│ Application │───▶│  Unit of Work   │───▶│ Repository  │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │  Transaction    │
                    └─────────────────┘
```

## Participants

- **UnitOfWork**: Maintains list of objects and coordinates persistence
- **Repository**: Provides access to entities
- **Entity**: Domain object being tracked
- **Transaction**: Manages database transaction

## Implementation

### Unit of Work Interface

```java
public interface UnitOfWork {
    void registerNew(Object entity);
    void registerDirty(Object entity);
    void registerDeleted(Object entity);
    void registerClean(Object entity);
    boolean commit();
    void rollback();
    boolean isInTransaction();
    void clear();
}
```

### Unit of Work Implementation

```java
public class DefaultUnitOfWork implements UnitOfWork {
    private List<Object> newObjects;
    private List<Object> dirtyObjects;
    private List<Object> deletedObjects;
    private Map<Class<?>, Repository<?, ?>> repositories;
    private boolean inTransaction;
    
    public DefaultUnitOfWork() {
        this.newObjects = new ArrayList<>();
        this.dirtyObjects = new ArrayList<>();
        this.deletedObjects = new ArrayList<>();
        this.repositories = new HashMap<>();
        this.inTransaction = false;
    }
    
    @Override
    public void registerNew(Object entity) {
        if (!newObjects.contains(entity)) {
            newObjects.add(entity);
        }
    }
    
    @Override
    public void registerDirty(Object entity) {
        if (!dirtyObjects.contains(entity) && !newObjects.contains(entity)) {
            dirtyObjects.add(entity);
        }
    }
    
    @Override
    public void registerDeleted(Object entity) {
        if (newObjects.contains(entity)) {
            newObjects.remove(entity);
        } else if (dirtyObjects.contains(entity)) {
            dirtyObjects.remove(entity);
        }
        if (!deletedObjects.contains(entity)) {
            deletedObjects.add(entity);
        }
    }
    
    @Override
    public void registerClean(Object entity) {
        // Clean objects don't need special tracking
    }
    
    @Override
    public boolean commit() {
        if (!inTransaction) {
            throw new IllegalStateException("Not in transaction");
        }
        
        try {
            // Insert new objects
            for (Object entity : newObjects) {
                Repository repository = getRepositoryForEntity(entity);
                repository.save(entity);
            }
            
            // Update dirty objects
            for (Object entity : dirtyObjects) {
                Repository repository = getRepositoryForEntity(entity);
                repository.save(entity);
            }
            
            // Delete objects
            for (Object entity : deletedObjects) {
                Repository repository = getRepositoryForEntity(entity);
                repository.delete(entity);
            }
            
            // Clear all lists
            clear();
            
            return true;
        } catch (Exception e) {
            rollback();
            return false;
        }
    }
    
    @Override
    public void rollback() {
        newObjects.clear();
        dirtyObjects.clear();
        deletedObjects.clear();
        inTransaction = false;
    }
    
    @Override
    public boolean isInTransaction() {
        return inTransaction;
    }
    
    @Override
    public void clear() {
        newObjects.clear();
        dirtyObjects.clear();
        deletedObjects.clear();
        inTransaction = false;
    }
    
    public void beginTransaction() {
        if (inTransaction) {
            throw new IllegalStateException("Already in transaction");
        }
        inTransaction = true;
    }
    
    public void registerRepository(Class<?> entityType, Repository<?, ?> repository) {
        repositories.put(entityType, repository);
    }
    
    @SuppressWarnings("unchecked")
    private Repository getRepositoryForEntity(Object entity) {
        Class<?> entityType = entity.getClass();
        Repository repository = repositories.get(entityType);
        
        if (repository == null) {
            throw new IllegalArgumentException("No repository registered for: " + entityType.getName());
        }
        
        return repository;
    }
    
    // Getters for testing/monitoring
    public int getNewObjectsCount() { return newObjects.size(); }
    public int getDirtyObjectsCount() { return dirtyObjects.size(); }
    public int getDeletedObjectsCount() { return deletedObjects.size(); }
}
```

### Repository Integration

```java
public class UnitOfWorkRepository<T, ID> implements Repository<T, ID> {
    private final Repository<T, ID> delegate;
    private final UnitOfWork unitOfWork;
    
    public UnitOfWorkRepository(Repository<T, ID> delegate, UnitOfWork unitOfWork) {
        this.delegate = delegate;
        this.unitOfWork = unitOfWork;
    }
    
    @Override
    public T findById(ID id) {
        return delegate.findById(id);
    }
    
    @Override
    public List<T> findAll() {
        return delegate.findAll();
    }
    
    @Override
    public List<T> findBySpecification(Specification<T> spec) {
        return delegate.findBySpecification(spec);
    }
    
    @Override
    public T save(T entity) {
        if (unitOfWork.isInTransaction()) {
            unitOfWork.registerDirty(entity);
            return entity; // Don't save immediately, wait for commit
        } else {
            return delegate.save(entity);
        }
    }
    
    @Override
    public void delete(T entity) {
        if (unitOfWork.isInTransaction()) {
            unitOfWork.registerDeleted(entity);
        } else {
            delegate.delete(entity);
        }
    }
    
    @Override
    public void deleteById(ID id) {
        T entity = findById(id);
        if (entity != null) {
            delete(entity);
        }
    }
    
    @Override
    public boolean existsById(ID id) {
        return delegate.existsById(id);
    }
    
    @Override
    public long count() {
        return delegate.count();
    }
}
```

## Use Cases

### 1. Bank Transfer System

```java
public class BankTransferService {
    private final UnitOfWork unitOfWork;
    private final AccountRepository accountRepository;
    
    public BankTransferService(UnitOfWork unitOfWork, AccountRepository accountRepository) {
        this.unitOfWork = unitOfWork;
        this.accountRepository = accountRepository;
    }
    
    public boolean transferMoney(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        unitOfWork.beginTransaction();
        
        try {
            // Find accounts
            Account fromAccount = accountRepository.findById(fromAccountId);
            Account toAccount = accountRepository.findById(toAccountId);
            
            if (fromAccount == null || toAccount == null) {
                unitOfWork.rollback();
                return false;
            }
            
            // Check sufficient funds
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                unitOfWork.rollback();
                return false;
            }
            
            // Perform transfer
            fromAccount.debit(amount);
            toAccount.credit(amount);
            
            // Register changes with unit of work
            unitOfWork.registerDirty(fromAccount);
            unitOfWork.registerDirty(toAccount);
            
            // Create transaction record
            TransactionRecord record = new TransactionRecord(
                fromAccountId, toAccountId, amount, LocalDateTime.now()
            );
            unitOfWork.registerNew(record);
            
            // Commit transaction
            return unitOfWork.commit();
            
        } catch (Exception e) {
            unitOfWork.rollback();
            return false;
        }
    }
}

public class Account {
    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    
    public Account(String accountNumber, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }
    
    public void debit(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds");
        }
        balance = balance.subtract(amount);
    }
    
    public void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
}

public class TransactionRecord {
    private Long id;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    
    public TransactionRecord(Long fromAccountId, Long toAccountId, 
                           BigDecimal amount, LocalDateTime timestamp) {
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.timestamp = timestamp;
    }
    
    // Getters and setters
}

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
```

### 2. Order Processing System

```java
public class OrderProcessingService {
    private final UnitOfWork unitOfWork;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    
    public OrderProcessingService(UnitOfWork unitOfWork, OrderRepository orderRepository,
                                ProductRepository productRepository, InventoryService inventoryService) {
        this.unitOfWork = unitOfWork;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
    }
    
    public boolean processOrder(Order order) {
        unitOfWork.beginTransaction();
        
        try {
            // Validate order
            if (!validateOrder(order)) {
                unitOfWork.rollback();
                return false;
            }
            
            // Reserve inventory
            if (!reserveInventory(order)) {
                unitOfWork.rollback();
                return false;
            }
            
            // Calculate total
            BigDecimal total = calculateTotal(order);
            order.setTotalAmount(total);
            
            // Set order status
            order.setStatus("CONFIRMED");
            order.setProcessedDate(LocalDateTime.now());
            
            // Register changes
            unitOfWork.registerNew(order);
            
            // Process payment (simplified)
            if (!processPayment(order)) {
                unitOfWork.rollback();
                return false;
            }
            
            // Create order items
            for (OrderItemRequest item : order.getRequestedItems()) {
                OrderItem orderItem = new OrderItem(order, item.getProductId(), 
                                                  item.getQuantity(), item.getUnitPrice());
                unitOfWork.registerNew(orderItem);
                
                // Update product stock
                Product product = productRepository.findById(item.getProductId());
                product.setStock(product.getStock() - item.getQuantity());
                unitOfWork.registerDirty(product);
            }
            
            return unitOfWork.commit();
            
        } catch (Exception e) {
            unitOfWork.rollback();
            return false;
        }
    }
    
    private boolean validateOrder(Order order) {
        // Validate customer exists
        if (order.getCustomerId() == null) {
            return false;
        }
        
        // Validate order items
        if (order.getRequestedItems() == null || order.getRequestedItems().isEmpty()) {
            return false;
        }
        
        // Validate each item
        for (OrderItemRequest item : order.getRequestedItems()) {
            Product product = productRepository.findById(item.getProductId());
            if (product == null || product.getStock() < item.getQuantity()) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean reserveInventory(Order order) {
        for (OrderItemRequest item : order.getRequestedItems()) {
            if (!inventoryService.reserveStock(item.getProductId(), item.getQuantity())) {
                return false;
            }
        }
        return true;
    }
    
    private BigDecimal calculateTotal(Order order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest item : order.getRequestedItems()) {
            total = total.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        return total;
    }
    
    private boolean processPayment(Order order) {
        // Simplified payment processing
        // In real implementation, this would integrate with payment gateway
        return order.getTotalAmount().compareTo(BigDecimal.valueOf(10000)) <= 0; // Max order limit
    }
}

public class Order {
    private Long id;
    private Long customerId;
    private List<OrderItemRequest> requestedItems;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime processedDate;
    
    public Order(Long customerId, List<OrderItemRequest> requestedItems) {
        this.customerId = customerId;
        this.requestedItems = requestedItems;
        this.status = "PENDING";
    }
    
    // Getters and setters
}

public class OrderItemRequest {
    private Long productId;
    private int quantity;
    private BigDecimal unitPrice;
    
    public OrderItemRequest(Long productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
    
    // Getters
}

public class OrderItem {
    private Long id;
    private Order order;
    private Long productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    
    public OrderItem(Order order, Long productId, int quantity, BigDecimal unitPrice) {
        this.order = order;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    // Getters and setters
}

public class InventoryService {
    private final Map<Long, Integer> reservedStock;
    
    public InventoryService() {
        this.reservedStock = new HashMap<>();
    }
    
    public boolean reserveStock(Long productId, int quantity) {
        // Simplified inventory reservation
        // In real implementation, this would check and reserve actual inventory
        return true;
    }
    
    public void releaseStock(Long productId, int quantity) {
        // Release reserved stock
    }
}
```

### 3. User Registration System

```java
public class UserRegistrationService {
    private final UnitOfWork unitOfWork;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    
    public UserRegistrationService(UnitOfWork unitOfWork, UserRepository userRepository,
                                 EmailService emailService, PasswordEncoder passwordEncoder) {
        this.unitOfWork = unitOfWork;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }
    
    public boolean registerUser(String username, String email, String rawPassword) {
        unitOfWork.beginTransaction();
        
        try {
            // Validate user doesn't exist
            if (userRepository.existsByUsername(username)) {
                throw new UserAlreadyExistsException("Username already exists: " + username);
            }
            
            if (userRepository.existsByEmail(email)) {
                throw new UserAlreadyExistsException("Email already exists: " + email);
            }
            
            // Create user
            String encodedPassword = passwordEncoder.encode(rawPassword);
            User user = new User(username, email, encodedPassword);
            user.setActive(false); // Require email verification
            user.setRegistrationDate(LocalDateTime.now());
            
            // Generate verification token
            String verificationToken = generateVerificationToken();
            user.setVerificationToken(verificationToken);
            
            // Register user with unit of work
            unitOfWork.registerNew(user);
            
            // Create user profile
            UserProfile profile = new UserProfile(user.getId());
            unitOfWork.registerNew(profile);
            
            // Create default user settings
            UserSettings settings = new UserSettings(user.getId());
            unitOfWork.registerNew(settings);
            
            // Send verification email
            if (!emailService.sendVerificationEmail(email, verificationToken)) {
                throw new EmailSendingException("Failed to send verification email");
            }
            
            return unitOfWork.commit();
            
        } catch (Exception e) {
            unitOfWork.rollback();
            return false;
        }
    }
    
    public boolean verifyUserEmail(String token) {
        unitOfWork.beginTransaction();
        
        try {
            // Find user by verification token
            Optional<User> optionalUser = userRepository.findByVerificationToken(token);
            if (!optionalUser.isPresent()) {
                unitOfWork.rollback();
                return false;
            }
            
            User user = optionalUser.get();
            user.setActive(true);
            user.setVerificationToken(null);
            user.setEmailVerifiedDate(LocalDateTime.now());
            
            unitOfWork.registerDirty(user);
            
            return unitOfWork.commit();
            
        } catch (Exception e) {
            unitOfWork.rollback();
            return false;
        }
    }
    
    private String generateVerificationToken() {
        // Generate a random verification token
        return UUID.randomUUID().toString();
    }
}

public class User {
    private Long id;
    private String username;
    private String email;
    private String password;
    private boolean active;
    private String verificationToken;
    private LocalDateTime registrationDate;
    private LocalDateTime emailVerifiedDate;
    
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    // Getters and setters
}

public class UserProfile {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private LocalDate birthday;
    
    public UserProfile(Long userId) {
        this.userId = userId;
    }
    
    // Getters and setters
}

public class UserSettings {
    private Long id;
    private Long userId;
    private String theme;
    private String language;
    private boolean emailNotifications;
    
    public UserSettings(Long userId) {
        this.userId = userId;
        this.theme = "default";
        this.language = "en";
        this.emailNotifications = true;
    }
    
    // Getters and setters
}

public interface EmailService {
    boolean sendVerificationEmail(String email, String token);
}

public class EmailServiceImpl implements EmailService {
    @Override
    public boolean sendVerificationEmail(String email, String token) {
        // Send verification email
        System.out.println("Sending verification email to: " + email + " with token: " + token);
        return true;
    }
}

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}

public class EmailSendingException extends RuntimeException {
    public EmailSendingException(String message) {
        super(message);
    }
}
```

## Advanced Features

### 1. Nested Unit of Work

```java
public class NestedUnitOfWork extends DefaultUnitOfWork {
    private final Stack<UnitOfWork> nestedUnits;
    
    public NestedUnitOfWork() {
        this.nestedUnits = new Stack<>();
    }
    
    public void beginNestedTransaction() {
        NestedUnitOfWork nested = new NestedUnitOfWork();
        nestedUnits.push(nested);
        nested.beginTransaction();
    }
    
    public boolean commitNestedTransaction() {
        if (nestedUnits.isEmpty()) {
            throw new IllegalStateException("No nested transaction to commit");
        }
        
        UnitOfWork nested = nestedUnits.pop();
        boolean success = nested.commit();
        
        if (!success) {
            // If nested transaction fails, rollback all nested transactions
            rollbackAllNested();
        }
        
        return success;
    }
    
    public void rollbackNestedTransaction() {
        if (!nestedUnits.isEmpty()) {
            nestedUnits.pop().rollback();
        }
    }
    
    private void rollbackAllNested() {
        while (!nestedUnits.isEmpty()) {
            nestedUnits.pop().rollback();
        }
    }
    
    @Override
    public boolean commit() {
        if (!nestedUnits.isEmpty()) {
            throw new IllegalStateException("Cannot commit with active nested transactions");
        }
        return super.commit();
    }
}
```

### 2. Unit of Work with Change Tracking

```java
public class ChangeTrackingUnitOfWork extends DefaultUnitOfWork {
    private final Map<Object, EntitySnapshot> originalStates;
    
    public ChangeTrackingUnitOfWork() {
        this.originalStates = new HashMap<>();
    }
    
    @Override
    public void registerDirty(Object entity) {
        if (!originalStates.containsKey(entity)) {
            originalStates.put(entity, createSnapshot(entity));
        }
        super.registerDirty(entity);
    }
    
    @Override
    public boolean commit() {
        // Track changes before committing
        Map<Object, EntityChanges> changes = getChanges();
        
        boolean success = super.commit();
        
        if (success) {
            // Log changes or send notifications
            for (EntityChanges change : changes.values()) {
                logChange(change);
            }
            originalStates.clear();
        }
        
        return success;
    }
    
    public Map<Object, EntityChanges> getChanges() {
        Map<Object, EntityChanges> changes = new HashMap<>();
        
        for (Object entity : getDirtyObjects()) {
            EntitySnapshot original = originalStates.get(entity);
            if (original != null) {
                EntityChanges change = new EntityChanges(entity, original, createSnapshot(entity));
                changes.put(entity, change);
            }
        }
        
        return changes;
    }
    
    private EntitySnapshot createSnapshot(Object entity) {
        // Create a snapshot of the entity's current state
        // This is a simplified implementation
        return new EntitySnapshot(entity);
    }
    
    private void logChange(EntityChanges change) {
        System.out.println("Entity changed: " + change.getEntity().getClass().getSimpleName());
        // Log detailed changes
    }
}

public class EntitySnapshot {
    private final Object entity;
    private final Map<String, Object> fieldValues;
    
    public EntitySnapshot(Object entity) {
        this.entity = entity;
        this.fieldValues = new HashMap<>();
        captureFieldValues();
    }
    
    private void captureFieldValues() {
        // Use reflection to capture field values
        // This is a simplified implementation
    }
    
    public Object getFieldValue(String fieldName) {
        return fieldValues.get(fieldName);
    }
}

public class EntityChanges {
    private final Object entity;
    private final EntitySnapshot original;
    private final EntitySnapshot current;
    
    public EntityChanges(Object entity, EntitySnapshot original, EntitySnapshot current) {
        this.entity = entity;
        this.original = original;
        this.current = current;
    }
    
    public Object getEntity() { return entity; }
    public EntitySnapshot getOriginal() { return original; }
    public EntitySnapshot getCurrent() { return current; }
    
    public boolean hasChanged(String fieldName) {
        return !Objects.equals(original.getFieldValue(fieldName), 
                             current.getFieldValue(fieldName));
    }
}
```

### 3. Unit of Work Factory

```java
public class UnitOfWorkFactory {
    private static final ThreadLocal<UnitOfWork> currentUnitOfWork = new ThreadLocal<>();
    
    public static UnitOfWork createUnitOfWork() {
        UnitOfWork uow = new DefaultUnitOfWork();
        currentUnitOfWork.set(uow);
        return uow;
    }
    
    public static UnitOfWork getCurrent() {
        UnitOfWork uow = currentUnitOfWork.get();
        if (uow == null) {
            throw new IllegalStateException("No current Unit of Work");
        }
        return uow;
    }
    
    public static boolean hasCurrent() {
        return currentUnitOfWork.get() != null;
    }
    
    public static void removeCurrent() {
        currentUnitOfWork.remove();
    }
    
    public static <T> T executeInUnitOfWork(UnitOfWorkCallback<T> callback) {
        UnitOfWork uow = createUnitOfWork();
        try {
            uow.beginTransaction();
            T result = callback.execute(uow);
            uow.commit();
            return result;
        } catch (Exception e) {
            uow.rollback();
            throw new RuntimeException("Unit of Work execution failed", e);
        } finally {
            removeCurrent();
        }
    }
}

public interface UnitOfWorkCallback<T> {
    T execute(UnitOfWork unitOfWork) throws Exception;
}
```

## Benefits

1. **Atomicity**: Ensures all operations succeed or fail together
2. **Consistency**: Maintains data consistency across operations
3. **Isolation**: Provides transaction isolation
4. **Performance**: Reduces database round trips
5. **Change Tracking**: Tracks what has changed for auditing

## Drawbacks

1. **Complexity**: Adds complexity to the architecture
2. **Memory Usage**: Keeps objects in memory until commit
3. **Concurrency**: Can lead to stale data issues
4. **Debugging**: Harder to debug transaction-related issues

## Related Patterns

- **Repository**: Often used together for data access
- **Transaction Script**: Alternative approach
- **Domain Model**: Works well with rich domain models
- **Data Mapper**: Can be combined for object-relational mapping

## Best Practices

1. **Keep Units Small**: Don't include too many operations in one unit
2. **Handle Failures**: Always handle rollback scenarios
3. **Monitor Performance**: Watch for memory usage and performance
4. **Use Timeouts**: Implement timeouts for long-running transactions
5. **Test Thoroughly**: Test both success and failure scenarios

## Example: E-commerce Order Processing

```java
public class OrderProcessingWorkflow {
    private final UnitOfWorkFactory uowFactory;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentService paymentService;
    private final ShippingService shippingService;
    
    public OrderProcessingWorkflow(UnitOfWorkFactory uowFactory,
                                 OrderRepository orderRepository,
                                 ProductRepository productRepository,
                                 PaymentService paymentService,
                                 ShippingService shippingService) {
        this.uowFactory = uowFactory;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentService = paymentService;
        this.shippingService = shippingService;
    }
    
    public OrderProcessingResult processOrder(OrderRequest request) {
        return UnitOfWorkFactory.executeInUnitOfWork(uow -> {
            try {
                // Step 1: Validate and create order
                Order order = createOrder(request, uow);
                
                // Step 2: Reserve inventory
                reserveInventory(order, uow);
                
                // Step 3: Process payment
                PaymentResult payment = paymentService.processPayment(
                    order.getTotalAmount(), request.getPaymentInfo());
                
                if (!payment.isSuccessful()) {
                    throw new PaymentException("Payment failed: " + payment.getErrorMessage());
                }
                
                // Step 4: Create shipment
                Shipment shipment = shippingService.createShipment(order);
                uow.registerNew(shipment);
                
                // Step 5: Update order status
                order.setStatus("PROCESSING");
                order.setPaymentId(payment.getTransactionId());
                order.setShipment(shipment);
                uow.registerDirty(order);
                
                return new OrderProcessingResult(true, order.getId(), "Order processed successfully");
                
            } catch (Exception e) {
                // All changes will be rolled back automatically
                return new OrderProcessingResult(false, null, e.getMessage());
            }
        });
    }
    
    private Order createOrder(OrderRequest request, UnitOfWork uow) {
        Order order = new Order(request.getCustomerId());
        
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId());
            if (product == null) {
                throw new ProductNotFoundException("Product not found: " + itemRequest.getProductId());
            }
            
            OrderItem item = new OrderItem(order, product, itemRequest.getQuantity());
            order.addItem(item);
            uow.registerNew(item);
        }
        
        order.calculateTotal();
        uow.registerNew(order);
        return order;
    }
    
    private void reserveInventory(Order order, UnitOfWork uow) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName());
            }
            
            product.setStock(product.getStock() - item.getQuantity());
            uow.registerDirty(product);
        }
    }
}

public class OrderProcessingResult {
    private final boolean success;
    private final Long orderId;
    private final String message;
    
    public OrderProcessingResult(boolean success, Long orderId, String message) {
        this.success = success;
        this.orderId = orderId;
        this.message = message;
    }
    
    public boolean isSuccess() { return success; }
    public Long getOrderId() { return orderId; }
    public String getMessage() { return message; }
}

// Supporting classes and interfaces would follow similar patterns
```

## Conclusion

The Unit of Work Pattern is essential for maintaining data consistency and implementing complex business transactions. It provides a clean way to track changes across multiple objects and ensures that all related operations succeed or fail together. The pattern is particularly valuable in enterprise applications where maintaining data integrity across multiple repositories is critical.
