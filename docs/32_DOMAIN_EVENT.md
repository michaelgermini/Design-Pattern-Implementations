# Domain Event Pattern

## Overview

The **Domain Event Pattern** captures important business events that occur within a domain. Domain events represent something that happened in the past and are used to communicate changes between different parts of the system.

## Intent

- Capture important business events
- Communicate changes between bounded contexts
- Enable event-driven architecture
- Provide audit trail of business activities
- Decouple domain logic from side effects

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│  Aggregate  │───▶│  Domain Event   │───▶│ Event       │
│             │    │                 │    │ Handler     │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │ Event Store     │
                    └─────────────────┘
```

## Participants

- **DomainEvent**: Represents a business event
- **Aggregate**: Entity that raises domain events
- **EventHandler**: Processes domain events
- **EventStore**: Persists domain events

## Implementation

### Domain Event Base Class

```java
public abstract class DomainEvent {
    private final String eventId;
    private final LocalDateTime occurredOn;
    private final String aggregateId;
    private final String aggregateType;
    private final long version;
    
    protected DomainEvent(String aggregateId, String aggregateType, long version) {
        this.eventId = UUID.randomUUID().toString();
        this.occurredOn = LocalDateTime.now();
        this.aggregateId = aggregateId;
        this.aggregateType = aggregateType;
        this.version = version;
    }
    
    // Getters
    public String getEventId() { return eventId; }
    public LocalDateTime getOccurredOn() { return occurredOn; }
    public String getAggregateId() { return aggregateId; }
    public String getAggregateType() { return aggregateType; }
    public long getVersion() { return version; }
    
    public abstract String getEventType();
    
    @Override
    public String toString() {
        return String.format("%s[eventId=%s, aggregateId=%s, occurredOn=%s]", 
                           getEventType(), eventId, aggregateId, occurredOn);
    }
}
```

### Specific Domain Events

```java
public class OrderPlacedEvent extends DomainEvent {
    private final String customerId;
    private final BigDecimal totalAmount;
    private final List<OrderItem> items;
    
    public OrderPlacedEvent(String orderId, String customerId, 
                           BigDecimal totalAmount, List<OrderItem> items, long version) {
        super(orderId, "Order", version);
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.items = new ArrayList<>(items);
    }
    
    @Override
    public String getEventType() {
        return "OrderPlaced";
    }
    
    // Getters
    public String getOrderId() { return getAggregateId(); }
    public String getCustomerId() { return customerId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public List<OrderItem> getItems() { return new ArrayList<>(items); }
}

public class PaymentProcessedEvent extends DomainEvent {
    private final String orderId;
    private final BigDecimal amount;
    private final String paymentMethod;
    private final String transactionId;
    
    public PaymentProcessedEvent(String paymentId, String orderId, 
                                BigDecimal amount, String paymentMethod, 
                                String transactionId, long version) {
        super(paymentId, "Payment", version);
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
    }
    
    @Override
    public String getEventType() {
        return "PaymentProcessed";
    }
    
    // Getters
    public String getPaymentId() { return getAggregateId(); }
    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getTransactionId() { return transactionId; }
}

public class InventoryUpdatedEvent extends DomainEvent {
    private final String productId;
    private final int previousStock;
    private final int newStock;
    private final String reason;
    
    public InventoryUpdatedEvent(String productId, int previousStock, 
                                int newStock, String reason, long version) {
        super(productId, "Product", version);
        this.productId = productId;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.reason = reason;
    }
    
    @Override
    public String getEventType() {
        return "InventoryUpdated";
    }
    
    // Getters
    public String getProductId() { return productId; }
    public int getPreviousStock() { return previousStock; }
    public int getNewStock() { return newStock; }
    public String getReason() { return reason; }
    public int getStockChange() { return newStock - previousStock; }
}
```

### Aggregate with Domain Events

```java
public class Order {
    private String id;
    private String customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private long version;
    
    private List<DomainEvent> domainEvents;
    
    public Order(String customerId, List<OrderItem> items) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.PENDING;
        this.totalAmount = calculateTotal();
        this.createdAt = LocalDateTime.now();
        this.version = 0;
        this.domainEvents = new ArrayList<>();
        
        // Raise domain event
        addDomainEvent(new OrderPlacedEvent(id, customerId, totalAmount, items, version));
    }
    
    public void confirmPayment(String paymentId, BigDecimal amount, String paymentMethod) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Order is not in pending state");
        }
        
        status = OrderStatus.PAID;
        version++;
        
        // Raise domain event
        addDomainEvent(new PaymentProcessedEvent(paymentId, id, amount, 
                                                paymentMethod, paymentId, version));
    }
    
    public void shipOrder() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Order must be paid before shipping");
        }
        
        status = OrderStatus.SHIPPED;
        version++;
        
        // Raise domain event
        addDomainEvent(new OrderShippedEvent(id, LocalDateTime.now(), version));
    }
    
    private BigDecimal calculateTotal() {
        return items.stream()
                   .map(OrderItem::getTotalPrice)
                   .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    private void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }
    
    // Get and clear domain events
    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }
    
    public void clearDomainEvents() {
        domainEvents.clear();
    }
    
    // Getters
    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return new ArrayList<>(items); }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public long getVersion() { return version; }
}

public enum OrderStatus {
    PENDING, PAID, SHIPPED, DELIVERED, CANCELLED
}

public class OrderShippedEvent extends DomainEvent {
    private final LocalDateTime shippedAt;
    
    public OrderShippedEvent(String orderId, LocalDateTime shippedAt, long version) {
        super(orderId, "Order", version);
        this.shippedAt = shippedAt;
    }
    
    @Override
    public String getEventType() {
        return "OrderShipped";
    }
    
    public LocalDateTime getShippedAt() { return shippedAt; }
}
```

### Event Publishing System

```java
public interface DomainEventPublisher {
    void publish(DomainEvent event);
    void publishAll(List<DomainEvent> events);
}

public class SimpleDomainEventPublisher implements DomainEventPublisher {
    private final List<DomainEventSubscriber> subscribers;
    
    public SimpleDomainEventPublisher() {
        this.subscribers = new ArrayList<>();
    }
    
    public void subscribe(DomainEventSubscriber subscriber) {
        subscribers.add(subscriber);
    }
    
    public void unsubscribe(DomainEventSubscriber subscriber) {
        subscribers.remove(subscriber);
    }
    
    @Override
    public void publish(DomainEvent event) {
        for (DomainEventSubscriber subscriber : subscribers) {
            try {
                subscriber.handleEvent(event);
            } catch (Exception e) {
                // Log error but don't stop processing other subscribers
                System.err.println("Error handling event " + event + ": " + e.getMessage());
            }
        }
    }
    
    @Override
    public void publishAll(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            publish(event);
        }
    }
}

public interface DomainEventSubscriber {
    void handleEvent(DomainEvent event);
    boolean canHandle(DomainEvent event);
}
```

### Event Handlers

```java
public class OrderEventHandler implements DomainEventSubscriber {
    private final EmailService emailService;
    private final InventoryService inventoryService;
    
    public OrderEventHandler(EmailService emailService, InventoryService inventoryService) {
        this.emailService = emailService;
        this.inventoryService = inventoryService;
    }
    
    @Override
    public void handleEvent(DomainEvent event) {
        if (event instanceof OrderPlacedEvent) {
            handleOrderPlaced((OrderPlacedEvent) event);
        } else if (event instanceof PaymentProcessedEvent) {
            handlePaymentProcessed((PaymentProcessedEvent) event);
        } else if (event instanceof OrderShippedEvent) {
            handleOrderShipped((OrderShippedEvent) event);
        }
    }
    
    @Override
    public boolean canHandle(DomainEvent event) {
        return event instanceof OrderPlacedEvent ||
               event instanceof PaymentProcessedEvent ||
               event instanceof OrderShippedEvent;
    }
    
    private void handleOrderPlaced(OrderPlacedEvent event) {
        System.out.println("Processing order placed event: " + event.getOrderId());
        
        // Update inventory
        for (OrderItem item : event.getItems()) {
            inventoryService.reserveStock(item.getProductId(), item.getQuantity());
        }
        
        // Send confirmation email
        emailService.sendOrderConfirmation(event.getCustomerId(), event.getOrderId());
    }
    
    private void handlePaymentProcessed(PaymentProcessedEvent event) {
        System.out.println("Processing payment event: " + event.getPaymentId());
        
        // Update order status (if needed)
        // Send payment confirmation
        emailService.sendPaymentConfirmation(event.getOrderId(), event.getTransactionId());
    }
    
    private void handleOrderShipped(OrderShippedEvent event) {
        System.out.println("Processing order shipped event: " + event.getAggregateId());
        
        // Send shipping notification
        emailService.sendShippingNotification(event.getAggregateId(), event.getShippedAt());
    }
}

public class InventoryEventHandler implements DomainEventSubscriber {
    private final InventoryRepository inventoryRepository;
    
    public InventoryEventHandler(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }
    
    @Override
    public void handleEvent(DomainEvent event) {
        if (event instanceof InventoryUpdatedEvent) {
            handleInventoryUpdated((InventoryUpdatedEvent) event);
        }
    }
    
    @Override
    public boolean canHandle(DomainEvent event) {
        return event instanceof InventoryUpdatedEvent;
    }
    
    private void handleInventoryUpdated(InventoryUpdatedEvent event) {
        System.out.println("Processing inventory update: " + event.getProductId());
        
        // Log inventory change
        inventoryRepository.saveInventoryChange(
            event.getProductId(),
            event.getStockChange(),
            event.getReason(),
            event.getOccurredOn()
        );
        
        // Check for low stock alerts
        if (event.getNewStock() < 10) {
            sendLowStockAlert(event.getProductId(), event.getNewStock());
        }
    }
    
    private void sendLowStockAlert(String productId, int stock) {
        // Send alert to inventory manager
        System.out.println("ALERT: Low stock for product " + productId + ": " + stock + " remaining");
    }
}
```

## Use Cases

### 1. E-commerce Order Processing

```java
public class OrderService {
    private final OrderRepository orderRepository;
    private final DomainEventPublisher eventPublisher;
    
    public OrderService(OrderRepository orderRepository, DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }
    
    public Order createOrder(String customerId, List<OrderItem> items) {
        Order order = new Order(customerId, items);
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Publish domain events
        eventPublisher.publishAll(savedOrder.getDomainEvents());
        savedOrder.clearDomainEvents();
        
        return savedOrder;
    }
    
    public void processPayment(String orderId, String paymentMethod, BigDecimal amount) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Order not found: " + orderId);
        }
        
        // Process payment
        String paymentId = UUID.randomUUID().toString();
        order.confirmPayment(paymentId, amount, paymentMethod);
        
        // Save updated order
        orderRepository.save(order);
        
        // Publish domain events
        eventPublisher.publishAll(order.getDomainEvents());
        order.clearDomainEvents();
    }
    
    public void shipOrder(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Order not found: " + orderId);
        }
        
        order.shipOrder();
        
        // Save updated order
        orderRepository.save(order);
        
        // Publish domain events
        eventPublisher.publishAll(order.getDomainEvents());
        order.clearDomainEvents();
    }
}

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String message) {
        super(message);
    }
}
```

### 2. User Management with Events

```java
public class User {
    private String id;
    private String username;
    private String email;
    private boolean active;
    private LocalDateTime createdAt;
    private long version;
    
    private List<DomainEvent> domainEvents;
    
    public User(String username, String email) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.email = email;
        this.active = false; // Require email verification
        this.createdAt = LocalDateTime.now();
        this.version = 0;
        this.domainEvents = new ArrayList<>();
        
        // Raise domain event
        addDomainEvent(new UserRegisteredEvent(id, username, email, version));
    }
    
    public void verifyEmail() {
        if (active) {
            throw new IllegalStateException("User is already verified");
        }
        
        active = true;
        version++;
        
        // Raise domain event
        addDomainEvent(new UserVerifiedEvent(id, LocalDateTime.now(), version));
    }
    
    public void changeEmail(String newEmail) {
        if (!active) {
            throw new IllegalStateException("User must be verified to change email");
        }
        
        String oldEmail = this.email;
        this.email = newEmail;
        version++;
        
        // Raise domain event
        addDomainEvent(new UserEmailChangedEvent(id, oldEmail, newEmail, version));
    }
    
    public void deactivate() {
        if (!active) {
            throw new IllegalStateException("User is already inactive");
        }
        
        active = false;
        version++;
        
        // Raise domain event
        addDomainEvent(new UserDeactivatedEvent(id, LocalDateTime.now(), version));
    }
    
    private void addDomainEvent(DomainEvent event) {
        domainEvents.add(event);
    }
    
    // Get and clear domain events
    public List<DomainEvent> getDomainEvents() {
        return new ArrayList<>(domainEvents);
    }
    
    public void clearDomainEvents() {
        domainEvents.clear();
    }
    
    // Getters
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public long getVersion() { return version; }
}

public class UserRegisteredEvent extends DomainEvent {
    private final String username;
    private final String email;
    
    public UserRegisteredEvent(String userId, String username, String email, long version) {
        super(userId, "User", version);
        this.username = username;
        this.email = email;
    }
    
    @Override
    public String getEventType() {
        return "UserRegistered";
    }
    
    public String getUsername() { return username; }
    public String getEmail() { return email; }
}

public class UserVerifiedEvent extends DomainEvent {
    private final LocalDateTime verifiedAt;
    
    public UserVerifiedEvent(String userId, LocalDateTime verifiedAt, long version) {
        super(userId, "User", version);
        this.verifiedAt = verifiedAt;
    }
    
    @Override
    public String getEventType() {
        return "UserVerified";
    }
    
    public LocalDateTime getVerifiedAt() { return verifiedAt; }
}

public class UserEmailChangedEvent extends DomainEvent {
    private final String oldEmail;
    private final String newEmail;
    
    public UserEmailChangedEvent(String userId, String oldEmail, String newEmail, long version) {
        super(userId, "User", version);
        this.oldEmail = oldEmail;
        this.newEmail = newEmail;
    }
    
    @Override
    public String getEventType() {
        return "UserEmailChanged";
    }
    
    public String getOldEmail() { return oldEmail; }
    public String getNewEmail() { return newEmail; }
}

public class UserDeactivatedEvent extends DomainEvent {
    private final LocalDateTime deactivatedAt;
    
    public UserDeactivatedEvent(String userId, LocalDateTime deactivatedAt, long version) {
        super(userId, "User", version);
        this.deactivatedAt = deactivatedAt;
    }
    
    @Override
    public String getEventType() {
        return "UserDeactivated";
    }
    
    public LocalDateTime getDeactivatedAt() { return deactivatedAt; }
}

public class UserEventHandler implements DomainEventSubscriber {
    private final EmailService emailService;
    private final UserVerificationService verificationService;
    
    public UserEventHandler(EmailService emailService, UserVerificationService verificationService) {
        this.emailService = emailService;
        this.verificationService = verificationService;
    }
    
    @Override
    public void handleEvent(DomainEvent event) {
        if (event instanceof UserRegisteredEvent) {
            handleUserRegistered((UserRegisteredEvent) event);
        } else if (event instanceof UserVerifiedEvent) {
            handleUserVerified((UserVerifiedEvent) event);
        } else if (event instanceof UserEmailChangedEvent) {
            handleUserEmailChanged((UserEmailChangedEvent) event);
        } else if (event instanceof UserDeactivatedEvent) {
            handleUserDeactivated((UserDeactivatedEvent) event);
        }
    }
    
    @Override
    public boolean canHandle(DomainEvent event) {
        return event instanceof UserRegisteredEvent ||
               event instanceof UserVerifiedEvent ||
               event instanceof UserEmailChangedEvent ||
               event instanceof UserDeactivatedEvent;
    }
    
    private void handleUserRegistered(UserRegisteredEvent event) {
        System.out.println("Processing user registration: " + event.getUsername());
        
        // Send verification email
        String token = verificationService.generateVerificationToken(event.getAggregateId());
        emailService.sendVerificationEmail(event.getEmail(), token);
        
        // Log user registration
        System.out.println("User registered: " + event.getUsername() + " (" + event.getEmail() + ")");
    }
    
    private void handleUserVerified(UserVerifiedEvent event) {
        System.out.println("Processing user verification: " + event.getAggregateId());
        
        // Send welcome email
        emailService.sendWelcomeEmail(event.getAggregateId());
        
        // Update user statistics
        updateUserVerificationStatistics(event.getVerifiedAt());
    }
    
    private void handleUserEmailChanged(UserEmailChangedEvent event) {
        System.out.println("Processing email change for user: " + event.getAggregateId());
        
        // Send confirmation email to new address
        emailService.sendEmailChangeConfirmation(event.getNewEmail());
        
        // Send notification to old address
        emailService.sendEmailChangeNotification(event.getOldEmail());
    }
    
    private void handleUserDeactivated(UserDeactivatedEvent event) {
        System.out.println("Processing user deactivation: " + event.getAggregateId());
        
        // Send deactivation confirmation
        emailService.sendAccountDeactivationConfirmation(event.getAggregateId());
        
        // Clean up user data if needed
        cleanupUserData(event.getAggregateId());
    }
    
    private void updateUserVerificationStatistics(LocalDateTime verifiedAt) {
        // Update daily verification statistics
        System.out.println("Updated verification statistics for: " + verifiedAt.toLocalDate());
    }
    
    private void cleanupUserData(String userId) {
        // Clean up temporary data, cache, etc.
        System.out.println("Cleaned up data for deactivated user: " + userId);
    }
}
```

### 3. Event Store Implementation

```java
public interface EventStore {
    void save(DomainEvent event);
    void saveAll(List<DomainEvent> events);
    List<DomainEvent> getEventsForAggregate(String aggregateId);
    List<DomainEvent> getAllEvents();
    List<DomainEvent> getEventsByType(String eventType);
    List<DomainEvent> getEventsInDateRange(LocalDateTime start, LocalDateTime end);
}

public class InMemoryEventStore implements EventStore {
    private final List<DomainEvent> events;
    private final Map<String, List<DomainEvent>> eventsByAggregate;
    
    public InMemoryEventStore() {
        this.events = new ArrayList<>();
        this.eventsByAggregate = new HashMap<>();
    }
    
    @Override
    public void save(DomainEvent event) {
        events.add(event);
        eventsByAggregate.computeIfAbsent(event.getAggregateId(), k -> new ArrayList<>()).add(event);
    }
    
    @Override
    public void saveAll(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            save(event);
        }
    }
    
    @Override
    public List<DomainEvent> getEventsForAggregate(String aggregateId) {
        return new ArrayList<>(eventsByAggregate.getOrDefault(aggregateId, new ArrayList<>()));
    }
    
    @Override
    public List<DomainEvent> getAllEvents() {
        return new ArrayList<>(events);
    }
    
    @Override
    public List<DomainEvent> getEventsByType(String eventType) {
        return events.stream()
                    .filter(event -> eventType.equals(event.getEventType()))
                    .collect(Collectors.toList());
    }
    
    @Override
    public List<DomainEvent> getEventsInDateRange(LocalDateTime start, LocalDateTime end) {
        return events.stream()
                    .filter(event -> !event.getOccurredOn().isBefore(start) && 
                                   !event.getOccurredOn().isAfter(end))
                    .collect(Collectors.toList());
    }
    
    public void clear() {
        events.clear();
        eventsByAggregate.clear();
    }
    
    public int size() {
        return events.size();
    }
}

public class EventStorePublisher implements DomainEventPublisher {
    private final EventStore eventStore;
    private final DomainEventPublisher delegatePublisher;
    
    public EventStorePublisher(EventStore eventStore, DomainEventPublisher delegatePublisher) {
        this.eventStore = eventStore;
        this.delegatePublisher = delegatePublisher;
    }
    
    @Override
    public void publish(DomainEvent event) {
        // Save to event store first
        eventStore.save(event);
        
        // Then publish to handlers
        delegatePublisher.publish(event);
    }
    
    @Override
    public void publishAll(List<DomainEvent> events) {
        // Save all to event store first
        eventStore.saveAll(events);
        
        // Then publish to handlers
        delegatePublisher.publishAll(events);
    }
}
```

## Advanced Features

### 1. Event Sourcing with Domain Events

```java
public class EventSourcedAggregate {
    protected String id;
    protected long version;
    protected List<DomainEvent> changes;
    
    protected EventSourcedAggregate() {
        this.changes = new ArrayList<>();
    }
    
    protected void applyChange(DomainEvent event) {
        applyEvent(event);
        changes.add(event);
        version++;
    }
    
    protected abstract void applyEvent(DomainEvent event);
    
    public List<DomainEvent> getUncommittedChanges() {
        return new ArrayList<>(changes);
    }
    
    public void markChangesAsCommitted() {
        changes.clear();
    }
    
    public void loadFromHistory(List<DomainEvent> history) {
        for (DomainEvent event : history) {
            applyEvent(event);
            version = event.getVersion();
        }
    }
}

public class EventSourcedOrder extends EventSourcedAggregate {
    private String customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private BigDecimal totalAmount;
    
    public EventSourcedOrder() {
        super();
    }
    
    public EventSourcedOrder(String customerId, List<OrderItem> items) {
        super();
        OrderPlacedEvent event = new OrderPlacedEvent(
            UUID.randomUUID().toString(), customerId, 
            calculateTotal(items), items, 0
        );
        applyChange(event);
    }
    
    public void confirmPayment(String paymentId, BigDecimal amount, String paymentMethod) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Order is not in pending state");
        }
        
        PaymentProcessedEvent event = new PaymentProcessedEvent(
            paymentId, id, amount, paymentMethod, paymentId, version
        );
        applyChange(event);
    }
    
    @Override
    protected void applyEvent(DomainEvent event) {
        if (event instanceof OrderPlacedEvent) {
            applyOrderPlaced((OrderPlacedEvent) event);
        } else if (event instanceof PaymentProcessedEvent) {
            applyPaymentProcessed((PaymentProcessedEvent) event);
        }
    }
    
    private void applyOrderPlaced(OrderPlacedEvent event) {
        this.id = event.getOrderId();
        this.customerId = event.getCustomerId();
        this.items = new ArrayList<>(event.getItems());
        this.status = OrderStatus.PENDING;
        this.totalAmount = event.getTotalAmount();
    }
    
    private void applyPaymentProcessed(PaymentProcessedEvent event) {
        this.status = OrderStatus.PAID;
    }
    
    private static BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                   .map(OrderItem::getTotalPrice)
                   .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Getters
    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return new ArrayList<>(items); }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public long getVersion() { return version; }
}
```

### 2. Event Versioning and Upcasting

```java
public interface EventUpcaster {
    boolean canUpcast(DomainEvent event);
    DomainEvent upcast(DomainEvent event);
}

public class OrderEventUpcaster implements EventUpcaster {
    @Override
    public boolean canUpcast(DomainEvent event) {
        return event instanceof OrderPlacedEvent && event.getVersion() < 2;
    }
    
    @Override
    public DomainEvent upcast(DomainEvent event) {
        OrderPlacedEvent oldEvent = (OrderPlacedEvent) event;
        
        // Add default shipping cost if missing in old events
        BigDecimal shippingCost = BigDecimal.ZERO; // Default for old events
        
        return new OrderPlacedEventV2(
            oldEvent.getOrderId(),
            oldEvent.getCustomerId(),
            oldEvent.getTotalAmount(),
            oldEvent.getItems(),
            shippingCost,
            oldEvent.getVersion()
        );
    }
}

public class OrderPlacedEventV2 extends OrderPlacedEvent {
    private final BigDecimal shippingCost;
    
    public OrderPlacedEventV2(String orderId, String customerId, BigDecimal totalAmount, 
                             List<OrderItem> items, BigDecimal shippingCost, long version) {
        super(orderId, customerId, totalAmount, items, version);
        this.shippingCost = shippingCost;
    }
    
    @Override
    public String getEventType() {
        return "OrderPlacedV2";
    }
    
    public BigDecimal getShippingCost() { return shippingCost; }
}

public class EventUpcasterProcessor {
    private final List<EventUpcaster> upcasters;
    
    public EventUpcasterProcessor(List<EventUpcaster> upcasters) {
        this.upcasters = upcasters;
    }
    
    public DomainEvent process(DomainEvent event) {
        DomainEvent current = event;
        
        for (EventUpcaster upcaster : upcasters) {
            if (upcaster.canUpcast(current)) {
                current = upcaster.upcast(current);
            }
        }
        
        return current;
    }
}
```

### 3. Asynchronous Event Processing

```java
public class AsynchronousEventPublisher implements DomainEventPublisher {
    private final ExecutorService executorService;
    private final DomainEventPublisher synchronousPublisher;
    private final EventStore eventStore;
    
    public AsynchronousEventPublisher(DomainEventPublisher synchronousPublisher, 
                                    EventStore eventStore) {
        this.executorService = Executors.newFixedThreadPool(10);
        this.synchronousPublisher = synchronousPublisher;
        this.eventStore = eventStore;
    }
    
    @Override
    public void publish(DomainEvent event) {
        // Save to event store synchronously
        eventStore.save(event);
        
        // Publish asynchronously
        executorService.submit(() -> {
            try {
                synchronousPublisher.publish(event);
            } catch (Exception e) {
                // Log error and possibly retry
                System.err.println("Error publishing event asynchronously: " + e.getMessage());
                handleFailedEvent(event);
            }
        });
    }
    
    @Override
    public void publishAll(List<DomainEvent> events) {
        // Save all to event store synchronously
        eventStore.saveAll(events);
        
        // Publish asynchronously
        for (DomainEvent event : events) {
            publish(event);
        }
    }
    
    private void handleFailedEvent(DomainEvent event) {
        // Implement retry logic or dead letter queue
        System.out.println("Handling failed event: " + event.getEventId());
    }
    
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }
}
```

## Benefits

1. **Decoupling**: Separates domain logic from side effects
2. **Audit Trail**: Provides complete history of business events
3. **Event-Driven Architecture**: Enables reactive systems
4. **Testability**: Easy to test event handling in isolation
5. **Scalability**: Can process events asynchronously
6. **Integration**: Facilitates integration with external systems

## Drawbacks

1. **Complexity**: Adds complexity to the architecture
2. **Eventual Consistency**: May lead to eventual consistency issues
3. **Debugging**: Harder to debug event-driven flows
4. **Versioning**: Requires careful event versioning
5. **Performance**: Event storage and processing overhead

## Related Patterns

- **Observer**: Similar notification mechanism
- **Command**: Can be combined with events
- **Saga**: Often used with domain events
- **CQRS**: Frequently used together

## Best Practices

1. **Keep Events Immutable**: Events should be immutable
2. **Use Past Tense**: Name events in past tense (OrderPlaced, not PlaceOrder)
3. **Include Context**: Include relevant context in events
4. **Version Events**: Plan for event versioning from the start
5. **Handle Failures**: Implement proper error handling for event processing

## Example: Complete E-commerce System

```java
public class EcommerceDomainEventSystem {
    private final EventStore eventStore;
    private final DomainEventPublisher eventPublisher;
    private final OrderService orderService;
    private final UserService userService;
    
    public EcommerceDomainEventSystem() {
        // Initialize components
        this.eventStore = new InMemoryEventStore();
        
        SimpleDomainEventPublisher syncPublisher = new SimpleDomainEventPublisher();
        this.eventPublisher = new EventStorePublisher(eventStore, syncPublisher);
        
        // Register event handlers
        syncPublisher.subscribe(new OrderEventHandler());
        syncPublisher.subscribe(new UserEventHandler());
        syncPublisher.subscribe(new InventoryEventHandler());
        
        // Initialize services
        this.orderService = new OrderService(eventPublisher);
        this.userService = new UserService(eventPublisher);
    }
    
    public void demonstrateDomainEvents() {
        System.out.println("=== Domain Event Pattern Demonstration ===\n");
        
        // 1. User registration
        System.out.println("1. User Registration:");
        User user = userService.registerUser("john_doe", "john@example.com", "password123");
        System.out.println("User registered with ID: " + user.getId());
        
        // 2. User verification
        System.out.println("\n2. User Verification:");
        userService.verifyUserEmail(user.getId());
        System.out.println("User verified");
        
        // 3. Order creation
        System.out.println("\n3. Order Creation:");
        List<OrderItem> items = Arrays.asList(
            new OrderItem("product-1", "Laptop", 1, new BigDecimal("999.99")),
            new OrderItem("product-2", "Mouse", 2, new BigDecimal("29.99"))
        );
        
        Order order = orderService.createOrder(user.getId(), items);
        System.out.println("Order created with ID: " + order.getId());
        
        // 4. Payment processing
        System.out.println("\n4. Payment Processing:");
        orderService.processPayment(order.getId(), "CREDIT_CARD", order.getTotalAmount());
        System.out.println("Payment processed");
        
        // 5. Order shipping
        System.out.println("\n5. Order Shipping:");
        orderService.shipOrder(order.getId());
        System.out.println("Order shipped");
        
        // 6. Event analysis
        System.out.println("\n6. Event Analysis:");
        List<DomainEvent> allEvents = eventStore.getAllEvents();
        System.out.println("Total events recorded: " + allEvents.size());
        
        Map<String, Long> eventTypes = allEvents.stream()
                                               .collect(Collectors.groupingBy(
                                                   DomainEvent::getEventType, Collectors.counting()));
        
        eventTypes.forEach((type, count) -> 
            System.out.println("  " + type + ": " + count));
        
        // 7. Order history reconstruction
        System.out.println("\n7. Order History Reconstruction:");
        List<DomainEvent> orderEvents = eventStore.getEventsForAggregate(order.getId());
        System.out.println("Order " + order.getId() + " event history:");
        orderEvents.forEach(event -> 
            System.out.println("  " + event.getOccurredOn() + ": " + event.getEventType()));
    }
    
    public static void main(String[] args) {
        EcommerceDomainEventSystem system = new EcommerceDomainEventSystem();
        system.demonstrateDomainEvents();
    }
}
```

## Conclusion

The Domain Event Pattern is essential for building event-driven systems and maintaining loose coupling between components. It provides a way to capture and communicate important business events, enabling better audit trails, integration capabilities, and system extensibility. Domain events are particularly valuable in complex business domains where multiple systems need to react to business changes.
