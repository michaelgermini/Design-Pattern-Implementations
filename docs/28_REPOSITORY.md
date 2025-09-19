# Repository Pattern

## Overview

The **Repository Pattern** provides a uniform interface for accessing and managing data entities. It acts as a collection-like interface for accessing domain objects, abstracting the underlying data storage mechanism.

## Intent

- Provide a uniform interface for data access
- Abstract the underlying data storage mechanism
- Enable testability by decoupling business logic from data access
- Centralize data access logic
- Support different data sources (database, web service, file system)

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│  Business   │───▶│   Repository    │───▶│ Data Access │
│   Logic     │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │ ConcreteRepo    │
                    └─────────────────┘
```

## Participants

- **Repository**: Defines the interface for data access operations
- **ConcreteRepository**: Implements the repository interface
- **Entity**: The domain object being managed
- **DataContext**: Provides access to the underlying data storage

## Implementation

### Repository Interface

```java
public interface Repository<T, ID> {
    T findById(ID id);
    List<T> findAll();
    List<T> findBySpecification(Specification<T> spec);
    T save(T entity);
    void delete(T entity);
    void deleteById(ID id);
    boolean existsById(ID id);
    long count();
}
```

### Generic Repository Implementation

```java
public abstract class AbstractRepository<T, ID> implements Repository<T, ID> {
    protected final Map<ID, T> storage;
    protected final Class<T> entityType;
    
    protected AbstractRepository(Class<T> entityType) {
        this.entityType = entityType;
        this.storage = new HashMap<>();
    }
    
    @Override
    public T findById(ID id) {
        return storage.get(id);
    }
    
    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }
    
    @Override
    public List<T> findBySpecification(Specification<T> spec) {
        return storage.values().stream()
                     .filter(spec::isSatisfiedBy)
                     .collect(Collectors.toList());
    }
    
    @Override
    public T save(T entity) {
        ID id = getEntityId(entity);
        storage.put(id, entity);
        return entity;
    }
    
    @Override
    public void delete(T entity) {
        ID id = getEntityId(entity);
        storage.remove(id);
    }
    
    @Override
    public void deleteById(ID id) {
        storage.remove(id);
    }
    
    @Override
    public boolean existsById(ID id) {
        return storage.containsKey(id);
    }
    
    @Override
    public long count() {
        return storage.size();
    }
    
    protected abstract ID getEntityId(T entity);
}
```

### Entity-Specific Repository

```java
public interface UserRepository extends Repository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    List<User> findByRole(String role);
    List<User> findActiveUsers();
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}

public interface ProductRepository extends Repository<Product, Long> {
    List<Product> findByCategory(String category);
    List<Product> findByPriceRange(double minPrice, double maxPrice);
    List<Product> findOutOfStock();
    List<Product> findByNameContaining(String keyword);
    void updateStock(Long productId, int newStock);
}
```

### Concrete Repository Implementation

```java
public class InMemoryUserRepository extends AbstractRepository<User, Long> 
                                   implements UserRepository {
    
    private long nextId = 1;
    
    public InMemoryUserRepository() {
        super(User.class);
    }
    
    @Override
    protected Long getEntityId(User user) {
        return user.getId();
    }
    
    @Override
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(nextId++);
        }
        return super.save(user);
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        return storage.values().stream()
                     .filter(user -> email.equals(user.getEmail()))
                     .findFirst();
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        return storage.values().stream()
                     .filter(user -> username.equals(user.getUsername()))
                     .findFirst();
    }
    
    @Override
    public List<User> findByRole(String role) {
        return storage.values().stream()
                     .filter(user -> role.equals(user.getRole()))
                     .collect(Collectors.toList());
    }
    
    @Override
    public List<User> findActiveUsers() {
        return storage.values().stream()
                     .filter(User::isActive)
                     .collect(Collectors.toList());
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return storage.values().stream()
                     .anyMatch(user -> email.equals(user.getEmail()));
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return storage.values().stream()
                     .anyMatch(user -> username.equals(user.getUsername()));
    }
}
```

## Use Cases

### 1. User Management System

```java
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public User createUser(String username, String email, String rawPassword) {
        // Validate input
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already exists: " + username);
        }
        
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already exists: " + email);
        }
        
        // Create user
        String encodedPassword = passwordEncoder.encode(rawPassword);
        User user = new User(username, email, encodedPassword);
        user.setActive(true);
        user.setRole("USER");
        
        return userRepository.save(user);
    }
    
    public Optional<User> authenticateUser(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        
        if (user.isPresent() && user.get().isActive()) {
            if (passwordEncoder.matches(password, user.get().getPassword())) {
                return user;
            }
        }
        
        return Optional.empty();
    }
    
    public List<User> findUsersByRole(String role) {
        return userRepository.findByRole(role);
    }
    
    public void deactivateUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            user.get().setActive(false);
            userRepository.save(user.get());
        }
    }
}

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
```

### 2. Product Catalog System

```java
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    
    public ProductService(ProductRepository productRepository, 
                         CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }
    
    public Product createProduct(String name, String description, 
                               double price, String categoryName, int stock) {
        // Validate category exists
        Optional<Category> category = categoryRepository.findByName(categoryName);
        if (!category.isPresent()) {
            throw new IllegalArgumentException("Category not found: " + categoryName);
        }
        
        // Create product
        Product product = new Product(name, description, price, category.get(), stock);
        return productRepository.save(product);
    }
    
    public List<Product> searchProducts(String keyword, String category, 
                                      double minPrice, double maxPrice) {
        Specification<Product> spec = new ProductSearchSpecification(keyword, category, minPrice, maxPrice);
        return productRepository.findBySpecification(spec);
    }
    
    public void updateStock(Long productId, int newStock) {
        productRepository.updateStock(productId, newStock);
    }
    
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findBySpecification(
            new LowStockSpecification(threshold)
        );
    }
    
    public ProductSummary getProductSummary() {
        List<Product> allProducts = productRepository.findAll();
        
        double totalValue = allProducts.stream()
                                     .mapToDouble(p -> p.getPrice() * p.getStock())
                                     .sum();
        
        int totalStock = allProducts.stream()
                                  .mapToInt(Product::getStock)
                                  .sum();
        
        Map<String, Long> categoryCount = allProducts.stream()
                                                   .collect(Collectors.groupingBy(
                                                       p -> p.getCategory().getName(),
                                                       Collectors.counting()
                                                   ));
        
        return new ProductSummary(allProducts.size(), totalValue, totalStock, categoryCount);
    }
}

public class ProductSearchSpecification extends AbstractSpecification<Product> {
    private String keyword;
    private String category;
    private double minPrice;
    private double maxPrice;
    
    public ProductSearchSpecification(String keyword, String category, 
                                    double minPrice, double maxPrice) {
        this.keyword = keyword;
        this.category = category;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }
    
    @Override
    public boolean isSatisfiedBy(Product product) {
        // Check keyword
        if (keyword != null && !keyword.trim().isEmpty()) {
            if (!product.getName().toLowerCase().contains(keyword.toLowerCase()) &&
                !product.getDescription().toLowerCase().contains(keyword.toLowerCase())) {
                return false;
            }
        }
        
        // Check category
        if (category != null && !category.trim().isEmpty()) {
            if (!category.equals(product.getCategory().getName())) {
                return false;
            }
        }
        
        // Check price range
        double price = product.getPrice();
        if (price < minPrice || price > maxPrice) {
            return false;
        }
        
        return true;
    }
}

public class LowStockSpecification extends AbstractSpecification<Product> {
    private int threshold;
    
    public LowStockSpecification(int threshold) {
        this.threshold = threshold;
    }
    
    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.getStock() <= threshold;
    }
}

public class ProductSummary {
    private int totalProducts;
    private double totalValue;
    private int totalStock;
    private Map<String, Long> categoryDistribution;
    
    public ProductSummary(int totalProducts, double totalValue, 
                         int totalStock, Map<String, Long> categoryDistribution) {
        this.totalProducts = totalProducts;
        this.totalValue = totalValue;
        this.totalStock = totalStock;
        this.categoryDistribution = categoryDistribution;
    }
    
    // Getters
    public int getTotalProducts() { return totalProducts; }
    public double getTotalValue() { return totalValue; }
    public int getTotalStock() { return totalStock; }
    public Map<String, Long> getCategoryDistribution() { return categoryDistribution; }
}
```

### 3. Order Management System

```java
public class OrderRepository extends AbstractRepository<Order, Long> {
    
    public OrderRepository() {
        super(Order.class);
    }
    
    @Override
    protected Long getEntityId(Order order) {
        return order.getId();
    }
    
    public List<Order> findByCustomerId(Long customerId) {
        return storage.values().stream()
                     .filter(order -> customerId.equals(order.getCustomer().getId()))
                     .collect(Collectors.toList());
    }
    
    public List<Order> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return storage.values().stream()
                     .filter(order -> {
                         LocalDateTime orderDate = order.getOrderDate();
                         return orderDate.isAfter(startDate) && orderDate.isBefore(endDate);
                     })
                     .collect(Collectors.toList());
    }
    
    public List<Order> findByStatus(String status) {
        return storage.values().stream()
                     .filter(order -> status.equals(order.getStatus()))
                     .collect(Collectors.toList());
    }
    
    public BigDecimal getTotalRevenue() {
        return storage.values().stream()
                     .filter(order -> "COMPLETED".equals(order.getStatus()))
                     .map(Order::getTotalAmount)
                     .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public Map<String, Long> getOrderStatusSummary() {
        return storage.values().stream()
                     .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
    }
}

public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public OrderService(OrderRepository orderRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    
    public Order createOrder(Long customerId, List<OrderItemRequest> items) {
        // Validate customer exists
        Optional<User> customer = userRepository.findById(customerId);
        if (!customer.isPresent()) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }
        
        // Create order
        Order order = new Order();
        order.setCustomer(customer.get());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        
        // Process order items
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItemRequest itemRequest : items) {
            Optional<Product> product = productRepository.findById(itemRequest.getProductId());
            if (!product.isPresent()) {
                throw new IllegalArgumentException("Product not found: " + itemRequest.getProductId());
            }
            
            if (product.get().getStock() < itemRequest.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.get().getName());
            }
            
            OrderItem item = new OrderItem();
            item.setProduct(product.get());
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.get().getPrice());
            
            BigDecimal itemTotal = product.get().getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            item.setTotalPrice(itemTotal);
            
            orderItems.add(item);
            totalAmount = totalAmount.add(itemTotal);
        }
        
        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);
        
        return orderRepository.save(order);
    }
    
    public Order fulfillOrder(Long orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (!optionalOrder.isPresent()) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        
        Order order = optionalOrder.get();
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Order cannot be fulfilled: " + order.getStatus());
        }
        
        // Update product stock
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            int newStock = product.getStock() - item.getQuantity();
            productRepository.updateStock(product.getId(), newStock);
        }
        
        order.setStatus("COMPLETED");
        return orderRepository.save(order);
    }
    
    public List<Order> getCustomerOrderHistory(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
    
    public OrderStatistics getOrderStatistics() {
        List<Order> allOrders = orderRepository.findAll();
        
        long totalOrders = allOrders.size();
        BigDecimal totalRevenue = orderRepository.getTotalRevenue();
        Map<String, Long> statusSummary = orderRepository.getOrderStatusSummary();
        
        // Calculate average order value
        BigDecimal avgOrderValue = totalOrders > 0 ? 
            totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
        
        return new OrderStatistics(totalOrders, totalRevenue, avgOrderValue, statusSummary);
    }
}

public class OrderItemRequest {
    private Long productId;
    private int quantity;
    
    public OrderItemRequest(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
    
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}

public class OrderStatistics {
    private long totalOrders;
    private BigDecimal totalRevenue;
    private BigDecimal averageOrderValue;
    private Map<String, Long> statusSummary;
    
    public OrderStatistics(long totalOrders, BigDecimal totalRevenue, 
                          BigDecimal averageOrderValue, Map<String, Long> statusSummary) {
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.averageOrderValue = averageOrderValue;
        this.statusSummary = statusSummary;
    }
    
    // Getters
    public long getTotalOrders() { return totalOrders; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public Map<String, Long> getStatusSummary() { return statusSummary; }
}
```

## Advanced Features

### 1. Repository with Caching

```java
public class CachedRepository<T, ID> extends AbstractRepository<T, ID> {
    private final Repository<T, ID> delegate;
    private final Map<ID, T> cache;
    private final long cacheTimeoutMillis;
    
    public CachedRepository(Repository<T, ID> delegate, long cacheTimeoutMillis) {
        super(null); // We don't use the parent storage
        this.delegate = delegate;
        this.cache = new HashMap<>();
        this.cacheTimeoutMillis = cacheTimeoutMillis;
    }
    
    @Override
    public T findById(ID id) {
        T cached = cache.get(id);
        if (cached != null) {
            return cached;
        }
        
        T entity = delegate.findById(id);
        if (entity != null) {
            cache.put(id, entity);
        }
        return entity;
    }
    
    @Override
    public T save(T entity) {
        T saved = delegate.save(entity);
        cache.put(getEntityId(saved), saved);
        return saved;
    }
    
    @Override
    public void delete(T entity) {
        delegate.delete(entity);
        cache.remove(getEntityId(entity));
    }
    
    public void clearCache() {
        cache.clear();
    }
    
    public void refreshCache(ID id) {
        cache.remove(id);
    }
}
```

### 2. Repository with Lazy Loading

```java
public class LazyLoadingRepository<T, ID> extends AbstractRepository<T, ID> {
    private final Repository<T, ID> delegate;
    private final Set<ID> loadedIds;
    
    public LazyLoadingRepository(Repository<T, ID> delegate) {
        super(null);
        this.delegate = delegate;
        this.loadedIds = new HashSet<>();
    }
    
    @Override
    public T findById(ID id) {
        if (!loadedIds.contains(id)) {
            T entity = delegate.findById(id);
            if (entity != null) {
                storage.put(id, entity);
                loadedIds.add(id);
            }
            return entity;
        }
        return storage.get(id);
    }
    
    @Override
    public List<T> findAll() {
        // Load all entities on first access
        if (storage.isEmpty()) {
            List<T> allEntities = delegate.findAll();
            for (T entity : allEntities) {
                ID id = getEntityId(entity);
                storage.put(id, entity);
                loadedIds.add(id);
            }
        }
        return super.findAll();
    }
    
    public boolean isLoaded(ID id) {
        return loadedIds.contains(id);
    }
    
    public void unload(ID id) {
        storage.remove(id);
        loadedIds.remove(id);
    }
}
```

### 3. Repository with Transactions

```java
public class TransactionalRepository<T, ID> extends AbstractRepository<T, ID> {
    private final Repository<T, ID> delegate;
    private final TransactionManager transactionManager;
    
    public TransactionalRepository(Repository<T, ID> delegate, 
                                 TransactionManager transactionManager) {
        super(null);
        this.delegate = delegate;
        this.transactionManager = transactionManager;
    }
    
    @Override
    public T save(T entity) {
        return transactionManager.executeInTransaction(() -> delegate.save(entity));
    }
    
    @Override
    public void delete(T entity) {
        transactionManager.executeInTransaction(() -> {
            delegate.delete(entity);
            return null;
        });
    }
    
    @Override
    public void deleteById(ID id) {
        transactionManager.executeInTransaction(() -> {
            delegate.deleteById(id);
            return null;
        });
    }
    
    // Other methods delegate directly
    @Override
    public T findById(ID id) {
        return delegate.findById(id);
    }
    
    @Override
    public List<T> findAll() {
        return delegate.findAll();
    }
}

public interface TransactionManager {
    <T> T executeInTransaction(Supplier<T> operation);
}

public class SimpleTransactionManager implements TransactionManager {
    @Override
    public <T> T executeInTransaction(Supplier<T> operation) {
        // Simple transaction management - in real implementation,
        // this would handle database transactions
        try {
            T result = operation.get();
            // commit
            return result;
        } catch (Exception e) {
            // rollback
            throw new RuntimeException("Transaction failed", e);
        }
    }
}
```

## Benefits

1. **Abstraction**: Hides data access details from business logic
2. **Testability**: Easy to mock repositories for unit testing
3. **Maintainability**: Centralized data access logic
4. **Flexibility**: Can switch data sources without changing business logic
5. **Consistency**: Uniform interface for all data operations

## Drawbacks

1. **Complexity**: Additional layer of abstraction
2. **Performance**: Can add overhead for simple operations
3. **Learning Curve**: Requires understanding of the pattern
4. **Boilerplate**: Can lead to repetitive repository implementations

## Related Patterns

- **Data Access Object (DAO)**: Similar intent but different scope
- **Unit of Work**: Often used together for transaction management
- **Specification**: Used for complex queries
- **Factory**: Can be used to create repository instances

## Best Practices

1. **Use Interfaces**: Define repository interfaces, not concrete classes
2. **Keep Simple**: Start with basic CRUD operations
3. **Add Specifications**: Use specifications for complex queries
4. **Handle Transactions**: Consider transaction management
5. **Test Thoroughly**: Test repositories with various scenarios

## Example: Complete E-commerce System

```java
public class EcommerceApplication {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    
    public EcommerceApplication() {
        // Initialize repositories
        this.userRepository = new InMemoryUserRepository();
        this.productRepository = new InMemoryProductRepository();
        this.orderRepository = new InMemoryOrderRepository();
        
        // Initialize services
        this.userService = new UserService(userRepository, new BCryptPasswordEncoder());
        this.productService = new ProductService(productRepository, new InMemoryCategoryRepository());
        this.orderService = new OrderService(orderRepository, productRepository, userRepository);
        
        // Seed data
        seedData();
    }
    
    private void seedData() {
        // Create categories
        Category electronics = new Category("Electronics");
        Category books = new Category("Books");
        categoryRepository.save(electronics);
        categoryRepository.save(books);
        
        // Create products
        productService.createProduct("Laptop", "High-performance laptop", 999.99, "Electronics", 10);
        productService.createProduct("Java Book", "Learn Java programming", 49.99, "Books", 25);
        productService.createProduct("Smartphone", "Latest smartphone", 699.99, "Electronics", 15);
        
        // Create users
        userService.createUser("john_doe", "john@example.com", "password123");
        userService.createUser("jane_smith", "jane@example.com", "password456");
    }
    
    public void demonstrateRepositoryPattern() {
        System.out.println("=== E-commerce System Demonstration ===\n");
        
        // 1. User management
        System.out.println("1. User Management:");
        Optional<User> user = userRepository.findByUsername("john_doe");
        if (user.isPresent()) {
            System.out.println("Found user: " + user.get().getUsername());
        }
        
        // 2. Product search
        System.out.println("\n2. Product Search:");
        List<Product> electronics = productRepository.findByCategory("Electronics");
        System.out.println("Electronics products:");
        electronics.forEach(p -> System.out.println("  - " + p.getName() + ": $" + p.getPrice()));
        
        // 3. Order creation
        System.out.println("\n3. Order Creation:");
        List<OrderItemRequest> items = Arrays.asList(
            new OrderItemRequest(1L, 1), // Laptop
            new OrderItemRequest(3L, 2)  // 2 Smartphones
        );
        
        try {
            Order order = orderService.createOrder(1L, items);
            System.out.println("Order created with ID: " + order.getId());
            System.out.println("Total amount: $" + order.getTotalAmount());
            
            // Fulfill the order
            orderService.fulfillOrder(order.getId());
            System.out.println("Order fulfilled successfully");
            
        } catch (Exception e) {
            System.out.println("Error creating order: " + e.getMessage());
        }
        
        // 4. Statistics
        System.out.println("\n4. System Statistics:");
        ProductSummary productSummary = productService.getProductSummary();
        System.out.println("Total products: " + productSummary.getTotalProducts());
        System.out.println("Total value: $" + productSummary.getTotalValue());
        
        OrderStatistics orderStats = orderService.getOrderStatistics();
        System.out.println("Total orders: " + orderStats.getTotalOrders());
        System.out.println("Total revenue: $" + orderStats.getTotalRevenue());
    }
    
    public static void main(String[] args) {
        EcommerceApplication app = new EcommerceApplication();
        app.demonstrateRepositoryPattern();
    }
}

// Additional repository implementations would follow the same pattern
public class InMemoryProductRepository extends AbstractRepository<Product, Long> 
                                      implements ProductRepository {
    // Implementation following the same pattern as UserRepository
}

public class InMemoryOrderRepository extends AbstractRepository<Order, Long> {
    // Implementation following the same pattern as UserRepository
}

public class InMemoryCategoryRepository extends AbstractRepository<Category, Long> {
    // Implementation for category management
}
```

## Conclusion

The Repository Pattern provides a clean, consistent way to access and manage data entities. It promotes separation of concerns by abstracting data access details from business logic, making applications more maintainable, testable, and flexible. The pattern is particularly valuable in complex applications that need to work with multiple data sources or require sophisticated querying capabilities.
