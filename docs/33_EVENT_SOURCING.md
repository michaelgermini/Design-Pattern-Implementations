# Event Sourcing Pattern

## Overview

The **Event Sourcing Pattern** stores the state of an application as a sequence of events. Instead of storing the current state of entities, the system stores all the events that led to the current state, allowing the state to be reconstructed by replaying the events.

## Intent

- Store application state as a sequence of events
- Provide complete audit trail of all changes
- Enable temporal queries and state reconstruction
- Support event-driven architecture
- Provide reliable event replay for debugging and analysis

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│  Command    │───▶│ Event Store     │───▶│  Events     │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │ Event Handler   │
                    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │   Projection    │
                    └─────────────────┘
```

## Participants

- **Event**: Represents a state change
- **EventStore**: Persists events in order
- **Aggregate**: Business entity that generates events
- **Projection**: Read model built from events
- **Command**: Initiates state changes

## Implementation

### Event Base Class

```java
public abstract class Event {
    private final String eventId;
    private final String aggregateId;
    private final String aggregateType;
    private final long version;
    private final LocalDateTime timestamp;
    private final Map<String, Object> metadata;
    
    protected Event(String aggregateId, String aggregateType, long version) {
        this.eventId = UUID.randomUUID().toString();
        this.aggregateId = aggregateId;
        this.aggregateType = aggregateType;
        this.version = version;
        this.timestamp = LocalDateTime.now();
        this.metadata = new HashMap<>();
    }
    
    // Getters
    public String getEventId() { return eventId; }
    public String getAggregateId() { return aggregateId; }
    public String getAggregateType() { return aggregateType; }
    public long getVersion() { return version; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public Map<String, Object> getMetadata() { return new HashMap<>(metadata); }
    
    public abstract String getEventType();
    
    public void addMetadata(String key, Object value) {
        metadata.put(key, value);
    }
    
    @Override
    public String toString() {
        return String.format("%s[aggregateId=%s, version=%d, timestamp=%s]", 
                           getEventType(), aggregateId, version, timestamp);
    }
}
```

### Event Store Interface

```java
public interface EventStore {
    void save(Event event);
    void saveAll(List<Event> events);
    List<Event> getEvents(String aggregateId);
    List<Event> getEvents(String aggregateId, long fromVersion);
    List<Event> getEvents(String aggregateId, long fromVersion, long toVersion);
    long getLatestVersion(String aggregateId);
    boolean exists(String aggregateId);
    List<Event> getAllEvents();
    List<Event> getEventsByType(String eventType);
    List<Event> getEventsInTimeRange(LocalDateTime start, LocalDateTime end);
}
```

### In-Memory Event Store Implementation

```java
public class InMemoryEventStore implements EventStore {
    private final Map<String, List<Event>> eventStreams;
    private final Map<String, Long> latestVersions;
    
    public InMemoryEventStore() {
        this.eventStreams = new HashMap<>();
        this.latestVersions = new HashMap<>();
    }
    
    @Override
    public synchronized void save(Event event) {
        String aggregateId = event.getAggregateId();
        List<Event> events = eventStreams.computeIfAbsent(aggregateId, k -> new ArrayList<>());
        
        // Check version ordering
        if (!events.isEmpty()) {
            long lastVersion = events.get(events.size() - 1).getVersion();
            if (event.getVersion() != lastVersion + 1) {
                throw new ConcurrencyException(
                    "Version conflict: expected " + (lastVersion + 1) + 
                    ", got " + event.getVersion());
            }
        }
        
        events.add(event);
        latestVersions.put(aggregateId, event.getVersion());
    }
    
    @Override
    public synchronized void saveAll(List<Event> events) {
        for (Event event : events) {
            save(event);
        }
    }
    
    @Override
    public synchronized List<Event> getEvents(String aggregateId) {
        List<Event> events = eventStreams.get(aggregateId);
        return events != null ? new ArrayList<>(events) : new ArrayList<>();
    }
    
    @Override
    public synchronized List<Event> getEvents(String aggregateId, long fromVersion) {
        List<Event> allEvents = getEvents(aggregateId);
        return allEvents.stream()
                       .filter(event -> event.getVersion() >= fromVersion)
                       .collect(Collectors.toList());
    }
    
    @Override
    public synchronized List<Event> getEvents(String aggregateId, long fromVersion, long toVersion) {
        List<Event> allEvents = getEvents(aggregateId);
        return allEvents.stream()
                       .filter(event -> event.getVersion() >= fromVersion && 
                                      event.getVersion() <= toVersion)
                       .collect(Collectors.toList());
    }
    
    @Override
    public synchronized long getLatestVersion(String aggregateId) {
        return latestVersions.getOrDefault(aggregateId, 0L);
    }
    
    @Override
    public synchronized boolean exists(String aggregateId) {
        return eventStreams.containsKey(aggregateId);
    }
    
    @Override
    public synchronized List<Event> getAllEvents() {
        return eventStreams.values().stream()
                          .flatMap(List::stream)
                          .sorted(Comparator.comparing(Event::getTimestamp))
                          .collect(Collectors.toList());
    }
    
    @Override
    public synchronized List<Event> getEventsByType(String eventType) {
        return getAllEvents().stream()
                           .filter(event -> eventType.equals(event.getEventType()))
                           .collect(Collectors.toList());
    }
    
    @Override
    public synchronized List<Event> getEventsInTimeRange(LocalDateTime start, LocalDateTime end) {
        return getAllEvents().stream()
                           .filter(event -> !event.getTimestamp().isBefore(start) && 
                                          !event.getTimestamp().isAfter(end))
                           .collect(Collectors.toList());
    }
    
    public synchronized void clear() {
        eventStreams.clear();
        latestVersions.clear();
    }
    
    public synchronized int size() {
        return eventStreams.size();
    }
}

public class ConcurrencyException extends RuntimeException {
    public ConcurrencyException(String message) {
        super(message);
    }
}
```

### Aggregate Base Class

```java
public abstract class EventSourcedAggregate {
    protected String id;
    protected long version;
    protected final List<Event> changes;
    
    protected EventSourcedAggregate() {
        this.changes = new ArrayList<>();
    }
    
    protected EventSourcedAggregate(String id) {
        this();
        this.id = id;
        this.version = 0;
    }
    
    protected void applyChange(Event event) {
        applyEvent(event);
        changes.add(event);
        version = event.getVersion();
    }
    
    protected abstract void applyEvent(Event event);
    
    public List<Event> getUncommittedChanges() {
        return new ArrayList<>(changes);
    }
    
    public void markChangesAsCommitted() {
        changes.clear();
    }
    
    public void loadFromHistory(List<Event> history) {
        for (Event event : history) {
            applyEvent(event);
            version = event.getVersion();
        }
    }
    
    // Getters
    public String getId() { return id; }
    public long getVersion() { return version; }
    public boolean hasUncommittedChanges() { return !changes.isEmpty(); }
}
```

### Bank Account Example

```java
public class BankAccount extends EventSourcedAggregate {
    private String accountNumber;
    private BigDecimal balance;
    private String ownerName;
    private boolean active;
    private LocalDateTime openedAt;
    
    // Constructor for new account
    public BankAccount(String accountNumber, String ownerName) {
        super(UUID.randomUUID().toString());
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        
        AccountOpenedEvent event = new AccountOpenedEvent(
            id, accountNumber, ownerName, LocalDateTime.now(), 1
        );
        applyChange(event);
    }
    
    // Constructor for loading from history
    public BankAccount(String id) {
        super(id);
    }
    
    public void deposit(BigDecimal amount, String description) {
        if (!active) {
            throw new IllegalStateException("Account is not active");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        
        FundsDepositedEvent event = new FundsDepositedEvent(
            id, amount, balance.add(amount), description, version + 1
        );
        applyChange(event);
    }
    
    public void withdraw(BigDecimal amount, String description) {
        if (!active) {
            throw new IllegalStateException("Account is not active");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        
        FundsWithdrawnEvent event = new FundsWithdrawnEvent(
            id, amount, balance.subtract(amount), description, version + 1
        );
        applyChange(event);
    }
    
    public void close(String reason) {
        if (!active) {
            throw new IllegalStateException("Account is already closed");
        }
        
        AccountClosedEvent event = new AccountClosedEvent(
            id, reason, LocalDateTime.now(), version + 1
        );
        applyChange(event);
    }
    
    @Override
    protected void applyEvent(Event event) {
        if (event instanceof AccountOpenedEvent) {
            applyAccountOpened((AccountOpenedEvent) event);
        } else if (event instanceof FundsDepositedEvent) {
            applyFundsDeposited((FundsDepositedEvent) event);
        } else if (event instanceof FundsWithdrawnEvent) {
            applyFundsWithdrawn((FundsWithdrawnEvent) event);
        } else if (event instanceof AccountClosedEvent) {
            applyAccountClosed((AccountClosedEvent) event);
        }
    }
    
    private void applyAccountOpened(AccountOpenedEvent event) {
        this.id = event.getAggregateId();
        this.accountNumber = event.getAccountNumber();
        this.ownerName = event.getOwnerName();
        this.balance = BigDecimal.ZERO;
        this.active = true;
        this.openedAt = event.getOpenedAt();
    }
    
    private void applyFundsDeposited(FundsDepositedEvent event) {
        this.balance = event.getNewBalance();
    }
    
    private void applyFundsWithdrawn(FundsWithdrawnEvent event) {
        this.balance = event.getNewBalance();
    }
    
    private void applyAccountClosed(AccountClosedEvent event) {
        this.active = false;
    }
    
    // Getters
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public String getOwnerName() { return ownerName; }
    public boolean isActive() { return active; }
    public LocalDateTime getOpenedAt() { return openedAt; }
}

// Event classes
public class AccountOpenedEvent extends Event {
    private final String accountNumber;
    private final String ownerName;
    private final LocalDateTime openedAt;
    
    public AccountOpenedEvent(String aggregateId, String accountNumber, 
                            String ownerName, LocalDateTime openedAt, long version) {
        super(aggregateId, "BankAccount", version);
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.openedAt = openedAt;
    }
    
    @Override
    public String getEventType() {
        return "AccountOpened";
    }
    
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public LocalDateTime getOpenedAt() { return openedAt; }
}

public class FundsDepositedEvent extends Event {
    private final BigDecimal amount;
    private final BigDecimal newBalance;
    private final String description;
    
    public FundsDepositedEvent(String aggregateId, BigDecimal amount, 
                             BigDecimal newBalance, String description, long version) {
        super(aggregateId, "BankAccount", version);
        this.amount = amount;
        this.newBalance = newBalance;
        this.description = description;
    }
    
    @Override
    public String getEventType() {
        return "FundsDeposited";
    }
    
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getNewBalance() { return newBalance; }
    public String getDescription() { return description; }
}

public class FundsWithdrawnEvent extends Event {
    private final BigDecimal amount;
    private final BigDecimal newBalance;
    private final String description;
    
    public FundsWithdrawnEvent(String aggregateId, BigDecimal amount, 
                             BigDecimal newBalance, String description, long version) {
        super(aggregateId, "BankAccount", version);
        this.amount = amount;
        this.newBalance = newBalance;
        this.description = description;
    }
    
    @Override
    public String getEventType() {
        return "FundsWithdrawn";
    }
    
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getNewBalance() { return newBalance; }
    public String getDescription() { return description; }
}

public class AccountClosedEvent extends Event {
    private final String reason;
    private final LocalDateTime closedAt;
    
    public AccountClosedEvent(String aggregateId, String reason, 
                            LocalDateTime closedAt, long version) {
        super(aggregateId, "BankAccount", version);
        this.reason = reason;
        this.closedAt = closedAt;
    }
    
    @Override
    public String getEventType() {
        return "AccountClosed";
    }
    
    public String getReason() { return reason; }
    public LocalDateTime getClosedAt() { return closedAt; }
}
```

## Use Cases

### 1. Repository with Event Sourcing

```java
public class EventSourcedRepository<T extends EventSourcedAggregate> {
    private final EventStore eventStore;
    private final Class<T> aggregateClass;
    
    public EventSourcedRepository(EventStore eventStore, Class<T> aggregateClass) {
        this.eventStore = eventStore;
        this.aggregateClass = aggregateClass;
    }
    
    public T findById(String id) {
        List<Event> events = eventStore.getEvents(id);
        if (events.isEmpty()) {
            return null;
        }
        
        try {
            Constructor<T> constructor = aggregateClass.getConstructor(String.class);
            T aggregate = constructor.newInstance(id);
            aggregate.loadFromHistory(events);
            return aggregate;
        } catch (Exception e) {
            throw new RuntimeException("Failed to reconstruct aggregate", e);
        }
    }
    
    public void save(T aggregate) {
        List<Event> changes = aggregate.getUncommittedChanges();
        if (!changes.isEmpty()) {
            eventStore.saveAll(changes);
            aggregate.markChangesAsCommitted();
        }
    }
    
    public boolean exists(String id) {
        return eventStore.exists(id);
    }
    
    public long getVersion(String id) {
        return eventStore.getLatestVersion(id);
    }
    
    public List<Event> getHistory(String id) {
        return eventStore.getEvents(id);
    }
    
    public List<Event> getHistory(String id, long fromVersion) {
        return eventStore.getEvents(id, fromVersion);
    }
}

public class BankAccountRepository extends EventSourcedRepository<BankAccount> {
    
    public BankAccountRepository(EventStore eventStore) {
        super(eventStore, BankAccount.class);
    }
    
    public BankAccount createAccount(String accountNumber, String ownerName) {
        BankAccount account = new BankAccount(accountNumber, ownerName);
        save(account);
        return account;
    }
    
    public List<BankAccount> findByOwner(String ownerName) {
        // This would require a read model/ projection
        // For simplicity, we'll return all accounts and filter
        List<String> allIds = getAllAggregateIds();
        return allIds.stream()
                    .map(this::findById)
                    .filter(account -> ownerName.equals(account.getOwnerName()))
                    .collect(Collectors.toList());
    }
    
    private List<String> getAllAggregateIds() {
        List<Event> allEvents = eventStore.getAllEvents();
        return allEvents.stream()
                       .map(Event::getAggregateId)
                       .distinct()
                       .collect(Collectors.toList());
    }
}
```

### 2. Projections for Read Models

```java
public interface Projection {
    void apply(Event event);
    String getProjectionType();
}

public class AccountBalanceProjection implements Projection {
    private final Map<String, BigDecimal> balances;
    private final Map<String, String> accountNames;
    
    public AccountBalanceProjection() {
        this.balances = new HashMap<>();
        this.accountNames = new HashMap<>();
    }
    
    @Override
    public void apply(Event event) {
        if (event instanceof AccountOpenedEvent) {
            applyAccountOpened((AccountOpenedEvent) event);
        } else if (event instanceof FundsDepositedEvent) {
            applyFundsDeposited((FundsDepositedEvent) event);
        } else if (event instanceof FundsWithdrawnEvent) {
            applyFundsWithdrawn((FundsWithdrawnEvent) event);
        } else if (event instanceof AccountClosedEvent) {
            applyAccountClosed((AccountClosedEvent) event);
        }
    }
    
    @Override
    public String getProjectionType() {
        return "AccountBalance";
    }
    
    private void applyAccountOpened(AccountOpenedEvent event) {
        balances.put(event.getAggregateId(), BigDecimal.ZERO);
        accountNames.put(event.getAggregateId(), event.getOwnerName());
    }
    
    private void applyFundsDeposited(FundsDepositedEvent event) {
        balances.compute(event.getAggregateId(), 
            (k, v) -> v != null ? v.add(event.getAmount()) : event.getAmount());
    }
    
    private void applyFundsWithdrawn(FundsWithdrawnEvent event) {
        balances.compute(event.getAggregateId(), 
            (k, v) -> v != null ? v.subtract(event.getAmount()) : BigDecimal.ZERO);
    }
    
    private void applyAccountClosed(AccountClosedEvent event) {
        // Keep balance for historical purposes
    }
    
    public BigDecimal getBalance(String accountId) {
        return balances.getOrDefault(accountId, BigDecimal.ZERO);
    }
    
    public String getAccountName(String accountId) {
        return accountNames.get(accountId);
    }
    
    public Map<String, BigDecimal> getAllBalances() {
        return new HashMap<>(balances);
    }
    
    public BigDecimal getTotalBalance() {
        return balances.values().stream()
                      .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

public class ProjectionManager {
    private final Map<String, Projection> projections;
    private final EventStore eventStore;
    
    public ProjectionManager(EventStore eventStore) {
        this.eventStore = eventStore;
        this.projections = new HashMap<>();
    }
    
    public void registerProjection(Projection projection) {
        projections.put(projection.getProjectionType(), projection);
        rebuildProjection(projection);
    }
    
    public <T extends Projection> T getProjection(Class<T> projectionClass) {
        String typeName = projectionClass.getSimpleName();
        Projection projection = projections.get(typeName);
        if (projection == null) {
            throw new IllegalArgumentException("Projection not found: " + typeName);
        }
        return projectionClass.cast(projection);
    }
    
    public void rebuildProjection(Projection projection) {
        // Clear existing state and rebuild from all events
        List<Event> allEvents = eventStore.getAllEvents();
        for (Event event : allEvents) {
            projection.apply(event);
        }
    }
    
    public void rebuildAllProjections() {
        for (Projection projection : projections.values()) {
            rebuildProjection(projection);
        }
    }
    
    public void processEvent(Event event) {
        for (Projection projection : projections.values()) {
            projection.apply(event);
        }
    }
}
```

### 3. Command Processing with Event Sourcing

```java
public interface Command {
    String getAggregateId();
    String getCommandType();
}

public interface CommandHandler<T extends Command> {
    List<Event> handle(T command);
    Class<T> getCommandType();
}

public class OpenAccountCommand implements Command {
    private final String accountNumber;
    private final String ownerName;
    
    public OpenAccountCommand(String accountNumber, String ownerName) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
    }
    
    @Override
    public String getAggregateId() {
        return accountNumber; // Use account number as ID for simplicity
    }
    
    @Override
    public String getCommandType() {
        return "OpenAccount";
    }
    
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
}

public class DepositFundsCommand implements Command {
    private final String accountId;
    private final BigDecimal amount;
    private final String description;
    
    public DepositFundsCommand(String accountId, BigDecimal amount, String description) {
        this.accountId = accountId;
        this.amount = amount;
        this.description = description;
    }
    
    @Override
    public String getAggregateId() {
        return accountId;
    }
    
    @Override
    public String getCommandType() {
        return "DepositFunds";
    }
    
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
}

public class WithdrawFundsCommand implements Command {
    private final String accountId;
    private final BigDecimal amount;
    private final String description;
    
    public WithdrawFundsCommand(String accountId, BigDecimal amount, String description) {
        this.accountId = accountId;
        this.amount = amount;
        this.description = description;
    }
    
    @Override
    public String getAggregateId() {
        return accountId;
    }
    
    @Override
    public String getCommandType() {
        return "WithdrawFunds";
    }
    
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
}

public class BankAccountCommandHandler implements CommandHandler<Command> {
    private final BankAccountRepository repository;
    
    public BankAccountCommandHandler(BankAccountRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public List<Event> handle(Command command) {
        if (command instanceof OpenAccountCommand) {
            return handleOpenAccount((OpenAccountCommand) command);
        } else if (command instanceof DepositFundsCommand) {
            return handleDepositFunds((DepositFundsCommand) command);
        } else if (command instanceof WithdrawFundsCommand) {
            return handleWithdrawFunds((WithdrawFundsCommand) command);
        }
        
        throw new IllegalArgumentException("Unknown command type: " + command.getCommandType());
    }
    
    @Override
    public Class<Command> getCommandType() {
        return Command.class;
    }
    
    private List<Event> handleOpenAccount(OpenAccountCommand command) {
        BankAccount account = repository.createAccount(
            command.getAccountNumber(), command.getOwnerName());
        return account.getUncommittedChanges();
    }
    
    private List<Event> handleDepositFunds(DepositFundsCommand command) {
        BankAccount account = repository.findById(command.getAggregateId());
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + command.getAggregateId());
        }
        
        account.deposit(command.getAmount(), command.getDescription());
        repository.save(account);
        return account.getUncommittedChanges();
    }
    
    private List<Event> handleWithdrawFunds(WithdrawFundsCommand command) {
        BankAccount account = repository.findById(command.getAggregateId());
        if (account == null) {
            throw new IllegalArgumentException("Account not found: " + command.getAggregateId());
        }
        
        account.withdraw(command.getAmount(), command.getDescription());
        repository.save(account);
        return account.getUncommittedChanges();
    }
}

public class CommandProcessor {
    private final Map<String, CommandHandler<?>> handlers;
    private final EventStore eventStore;
    
    public CommandProcessor(EventStore eventStore) {
        this.eventStore = eventStore;
        this.handlers = new HashMap<>();
    }
    
    public void registerHandler(CommandHandler<?> handler) {
        handlers.put(handler.getCommandType().getSimpleName(), handler);
    }
    
    public List<Event> processCommand(Command command) {
        CommandHandler<Command> handler = getHandler(command);
        List<Event> events = handler.handle(command);
        
        // Save events to event store
        eventStore.saveAll(events);
        
        return events;
    }
    
    @SuppressWarnings("unchecked")
    private CommandHandler<Command> getHandler(Command command) {
        String handlerKey = command.getCommandType();
        CommandHandler<?> handler = handlers.get(handlerKey);
        
        if (handler == null) {
            throw new IllegalArgumentException("No handler found for command: " + handlerKey);
        }
        
        return (CommandHandler<Command>) handler;
    }
}
```

## Advanced Features

### 1. Snapshot Support

```java
public interface Snapshot {
    String getAggregateId();
    long getVersion();
    LocalDateTime getTimestamp();
    Object getState();
}

public class BankAccountSnapshot implements Snapshot {
    private final String aggregateId;
    private final long version;
    private final LocalDateTime timestamp;
    private final BankAccountMemento state;
    
    public BankAccountSnapshot(String aggregateId, long version, 
                             LocalDateTime timestamp, BankAccountMemento state) {
        this.aggregateId = aggregateId;
        this.version = version;
        this.timestamp = timestamp;
        this.state = state;
    }
    
    @Override
    public String getAggregateId() { return aggregateId; }
    @Override
    public long getVersion() { return version; }
    @Override
    public LocalDateTime getTimestamp() { return timestamp; }
    @Override
    public Object getState() { return state; }
}

public class BankAccountMemento {
    private final String accountNumber;
    private final BigDecimal balance;
    private final String ownerName;
    private final boolean active;
    private final LocalDateTime openedAt;
    
    public BankAccountMemento(String accountNumber, BigDecimal balance, 
                            String ownerName, boolean active, LocalDateTime openedAt) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.ownerName = ownerName;
        this.active = active;
        this.openedAt = openedAt;
    }
    
    // Getters for reconstructing the aggregate
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getBalance() { return balance; }
    public String getOwnerName() { return ownerName; }
    public boolean isActive() { return active; }
    public LocalDateTime getOpenedAt() { return openedAt; }
}

public class SnapshotEventStore implements EventStore {
    private final EventStore delegate;
    private final Map<String, Snapshot> snapshots;
    private final int snapshotFrequency;
    
    public SnapshotEventStore(EventStore delegate, int snapshotFrequency) {
        this.delegate = delegate;
        this.snapshots = new HashMap<>();
        this.snapshotFrequency = snapshotFrequency;
    }
    
    @Override
    public void save(Event event) {
        delegate.save(event);
        
        // Create snapshot if needed
        if (shouldCreateSnapshot(event)) {
            createSnapshot(event);
        }
    }
    
    @Override
    public void saveAll(List<Event> events) {
        delegate.saveAll(events);
        
        // Create snapshot from last event if needed
        if (!events.isEmpty()) {
            Event lastEvent = events.get(events.size() - 1);
            if (shouldCreateSnapshot(lastEvent)) {
                createSnapshot(lastEvent);
            }
        }
    }
    
    @Override
    public List<Event> getEvents(String aggregateId) {
        Snapshot snapshot = snapshots.get(aggregateId);
        if (snapshot != null) {
            // Return events from snapshot version onwards
            return delegate.getEvents(aggregateId, snapshot.getVersion() + 1);
        }
        return delegate.getEvents(aggregateId);
    }
    
    // Other methods delegate to the underlying store
    @Override
    public List<Event> getEvents(String aggregateId, long fromVersion) {
        return delegate.getEvents(aggregateId, fromVersion);
    }
    
    @Override
    public List<Event> getEvents(String aggregateId, long fromVersion, long toVersion) {
        return delegate.getEvents(aggregateId, fromVersion, toVersion);
    }
    
    @Override
    public long getLatestVersion(String aggregateId) {
        return delegate.getLatestVersion(aggregateId);
    }
    
    @Override
    public boolean exists(String aggregateId) {
        return delegate.exists(aggregateId);
    }
    
    @Override
    public List<Event> getAllEvents() {
        return delegate.getAllEvents();
    }
    
    @Override
    public List<Event> getEventsByType(String eventType) {
        return delegate.getEventsByType(eventType);
    }
    
    @Override
    public List<Event> getEventsInTimeRange(LocalDateTime start, LocalDateTime end) {
        return delegate.getEventsInTimeRange(start, end);
    }
    
    private boolean shouldCreateSnapshot(Event event) {
        return event.getVersion() % snapshotFrequency == 0;
    }
    
    private void createSnapshot(Event event) {
        // This would need to reconstruct the aggregate to create a snapshot
        // For simplicity, we'll just store the event for now
        System.out.println("Creating snapshot for aggregate: " + event.getAggregateId() + 
                         " at version: " + event.getVersion());
    }
    
    public Snapshot getSnapshot(String aggregateId) {
        return snapshots.get(aggregateId);
    }
}
```

### 2. Event Versioning and Upcasting

```java
public interface EventUpcaster {
    boolean canUpcast(Event event);
    Event upcast(Event event);
}

public class AccountEventUpcaster implements EventUpcaster {
    @Override
    public boolean canUpcast(Event event) {
        return event instanceof FundsDepositedEvent && 
               event.getVersion() < 2;
    }
    
    @Override
    public Event upcast(Event event) {
        FundsDepositedEvent oldEvent = (FundsDepositedEvent) event;
        
        // Add transaction fee for old events
        BigDecimal transactionFee = BigDecimal.ZERO;
        
        return new FundsDepositedEventV2(
            oldEvent.getAggregateId(),
            oldEvent.getAmount(),
            oldEvent.getNewBalance(),
            oldEvent.getDescription(),
            transactionFee,
            oldEvent.getVersion()
        );
    }
}

public class FundsDepositedEventV2 extends FundsDepositedEvent {
    private final BigDecimal transactionFee;
    
    public FundsDepositedEventV2(String aggregateId, BigDecimal amount, 
                               BigDecimal newBalance, String description, 
                               BigDecimal transactionFee, long version) {
        super(aggregateId, amount, newBalance, description, version);
        this.transactionFee = transactionFee;
    }
    
    @Override
    public String getEventType() {
        return "FundsDepositedV2";
    }
    
    public BigDecimal getTransactionFee() { return transactionFee; }
}

public class VersionedEventStore implements EventStore {
    private final EventStore delegate;
    private final List<EventUpcaster> upcasters;
    
    public VersionedEventStore(EventStore delegate, List<EventUpcaster> upcasters) {
        this.delegate = delegate;
        this.upcasters = upcasters;
    }
    
    @Override
    public List<Event> getEvents(String aggregateId) {
        List<Event> events = delegate.getEvents(aggregateId);
        return upcastEvents(events);
    }
    
    @Override
    public List<Event> getEvents(String aggregateId, long fromVersion) {
        List<Event> events = delegate.getEvents(aggregateId, fromVersion);
        return upcastEvents(events);
    }
    
    @Override
    public List<Event> getEvents(String aggregateId, long fromVersion, long toVersion) {
        List<Event> events = delegate.getEvents(aggregateId, fromVersion, toVersion);
        return upcastEvents(events);
    }
    
    @Override
    public List<Event> getAllEvents() {
        List<Event> events = delegate.getAllEvents();
        return upcastEvents(events);
    }
    
    @Override
    public List<Event> getEventsByType(String eventType) {
        List<Event> events = delegate.getEventsByType(eventType);
        return upcastEvents(events);
    }
    
    @Override
    public List<Event> getEventsInTimeRange(LocalDateTime start, LocalDateTime end) {
        List<Event> events = delegate.getEventsInTimeRange(start, end);
        return upcastEvents(events);
    }
    
    // Save methods don't need upcasting
    @Override
    public void save(Event event) {
        delegate.save(event);
    }
    
    @Override
    public void saveAll(List<Event> events) {
        delegate.saveAll(events);
    }
    
    @Override
    public long getLatestVersion(String aggregateId) {
        return delegate.getLatestVersion(aggregateId);
    }
    
    @Override
    public boolean exists(String aggregateId) {
        return delegate.exists(aggregateId);
    }
    
    private List<Event> upcastEvents(List<Event> events) {
        return events.stream()
                    .map(this::upcastEvent)
                    .collect(Collectors.toList());
    }
    
    private Event upcastEvent(Event event) {
        Event current = event;
        for (EventUpcaster upcaster : upcasters) {
            if (upcaster.canUpcast(current)) {
                current = upcaster.upcast(current);
            }
        }
        return current;
    }
}
```

### 3. Event Replay for Analysis

```java
public class EventReplayService {
    private final EventStore eventStore;
    
    public EventReplayService(EventStore eventStore) {
        this.eventStore = eventStore;
    }
    
    public <T extends EventSourcedAggregate> T replayAggregate(String aggregateId, 
                                                             Class<T> aggregateClass) {
        List<Event> events = eventStore.getEvents(aggregateId);
        return replayAggregateFromEvents(aggregateId, events, aggregateClass);
    }
    
    public <T extends EventSourcedAggregate> T replayAggregateAtVersion(String aggregateId, 
                                                                       long version, 
                                                                       Class<T> aggregateClass) {
        List<Event> events = eventStore.getEvents(aggregateId, 1, version);
        return replayAggregateFromEvents(aggregateId, events, aggregateClass);
    }
    
    public <T extends EventSourcedAggregate> T replayAggregateInTimeRange(String aggregateId, 
                                                                         LocalDateTime start, 
                                                                         LocalDateTime end, 
                                                                         Class<T> aggregateClass) {
        List<Event> allEvents = eventStore.getEvents(aggregateId);
        List<Event> filteredEvents = allEvents.stream()
                                             .filter(event -> isInTimeRange(event, start, end))
                                             .collect(Collectors.toList());
        
        return replayAggregateFromEvents(aggregateId, filteredEvents, aggregateClass);
    }
    
    public List<Event> getAggregateHistory(String aggregateId) {
        return eventStore.getEvents(aggregateId);
    }
    
    public Map<String, List<Event>> getAllAggregateHistories() {
        List<Event> allEvents = eventStore.getAllEvents();
        return allEvents.stream()
                       .collect(Collectors.groupingBy(Event::getAggregateId));
    }
    
    public Map<String, Long> getAggregateVersionSummary() {
        Map<String, List<Event>> histories = getAllAggregateHistories();
        return histories.entrySet().stream()
                       .collect(Collectors.toMap(
                           Map.Entry::getKey,
                           entry -> (long) entry.getValue().size()
                       ));
    }
    
    public List<Event> getEventsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return eventStore.getEventsInTimeRange(start, end);
    }
    
    public Map<String, Integer> getEventTypeSummary() {
        List<Event> allEvents = eventStore.getAllEvents();
        return allEvents.stream()
                       .collect(Collectors.groupingBy(
                           Event::getEventType,
                           Collectors.summingInt(event -> 1)
                       ));
    }
    
    public void replayAllAggregates(Class<? extends EventSourcedAggregate> aggregateClass, 
                                  Consumer<EventSourcedAggregate> consumer) {
        Map<String, List<Event>> histories = getAllAggregateHistories();
        
        for (Map.Entry<String, List<Event>> entry : histories.entrySet()) {
            try {
                EventSourcedAggregate aggregate = replayAggregateFromEvents(
                    entry.getKey(), entry.getValue(), aggregateClass
                );
                consumer.accept(aggregate);
            } catch (Exception e) {
                System.err.println("Failed to replay aggregate: " + entry.getKey() + " - " + e.getMessage());
            }
        }
    }
    
    private <T extends EventSourcedAggregate> T replayAggregateFromEvents(String aggregateId, 
                                                                        List<Event> events, 
                                                                        Class<T> aggregateClass) {
        try {
            Constructor<T> constructor = aggregateClass.getConstructor(String.class);
            T aggregate = constructor.newInstance(aggregateId);
            aggregate.loadFromHistory(events);
            return aggregate;
        } catch (Exception e) {
            throw new RuntimeException("Failed to replay aggregate: " + aggregateId, e);
        }
    }
    
    private boolean isInTimeRange(Event event, LocalDateTime start, LocalDateTime end) {
        LocalDateTime eventTime = event.getTimestamp();
        return !eventTime.isBefore(start) && !eventTime.isAfter(end);
    }
}
```

## Benefits

1. **Complete Audit Trail**: Every state change is recorded
2. **Temporal Queries**: Can query state at any point in time
3. **Event Replay**: Can rebuild state from events
4. **Debugging**: Easy to understand what happened
5. **Performance**: Optimized read models via projections
6. **Scalability**: Event streams can be partitioned

## Drawbacks

1. **Complexity**: More complex than traditional CRUD
2. **Learning Curve**: Requires understanding of event sourcing
3. **Event Schema**: Events must be properly versioned
4. **Performance**: Replaying many events can be slow
5. **Storage**: Events accumulate over time

## Related Patterns

- **CQRS**: Often used together for separate read/write models
- **Domain Event**: Events represent business occurrences
- **Saga**: Manages long-running business processes
- **Event Store**: Persists events in sequence

## Best Practices

1. **Keep Events Small**: Focus on essential business data
2. **Use Descriptive Names**: Name events clearly (AccountOpened, not AccountCreate)
3. **Version Events**: Plan for event evolution from the start
4. **Test Event Replay**: Ensure aggregates can be rebuilt from events
5. **Monitor Performance**: Watch for slow event replay operations

## Example: Complete Banking System

```java
public class BankingSystemDemo {
    private final EventStore eventStore;
    private final BankAccountRepository accountRepository;
    private final CommandProcessor commandProcessor;
    private final ProjectionManager projectionManager;
    private final EventReplayService replayService;
    
    public BankingSystemDemo() {
        // Initialize components
        this.eventStore = new InMemoryEventStore();
        
        this.accountRepository = new BankAccountRepository(eventStore);
        
        BankAccountCommandHandler commandHandler = new BankAccountCommandHandler(accountRepository);
        this.commandProcessor = new CommandProcessor(eventStore);
        commandProcessor.registerHandler(commandHandler);
        
        this.projectionManager = new ProjectionManager(eventStore);
        projectionManager.registerProjection(new AccountBalanceProjection());
        
        this.replayService = new EventReplayService(eventStore);
    }
    
    public void demonstrateEventSourcing() {
        System.out.println("=== Event Sourcing Banking System Demo ===\n");
        
        // 1. Open accounts
        System.out.println("1. Opening Accounts:");
        OpenAccountCommand openCmd1 = new OpenAccountCommand("ACC001", "Alice Johnson");
        commandProcessor.processCommand(openCmd1);
        
        OpenAccountCommand openCmd2 = new OpenAccountCommand("ACC002", "Bob Smith");
        commandProcessor.processCommand(openCmd2);
        
        // 2. Make deposits
        System.out.println("\n2. Making Deposits:");
        DepositFundsCommand depositCmd1 = new DepositFundsCommand("ACC001", 
            new BigDecimal("1000.00"), "Initial deposit");
        commandProcessor.processCommand(depositCmd1);
        
        DepositFundsCommand depositCmd2 = new DepositFundsCommand("ACC002", 
            new BigDecimal("500.00"), "Initial deposit");
        commandProcessor.processCommand(depositCmd2);
        
        // 3. Make withdrawals
        System.out.println("\n3. Making Withdrawals:");
        WithdrawFundsCommand withdrawCmd1 = new WithdrawFundsCommand("ACC001", 
            new BigDecimal("200.00"), "ATM withdrawal");
        commandProcessor.processCommand(withdrawCmd1);
        
        // 4. Check balances via projection
        System.out.println("\n4. Account Balances (via Projection):");
        AccountBalanceProjection balanceProjection = 
            projectionManager.getProjection(AccountBalanceProjection.class);
        
        System.out.println("Alice's balance: $" + balanceProjection.getBalance("ACC001"));
        System.out.println("Bob's balance: $" + balanceProjection.getBalance("ACC002"));
        System.out.println("Total bank balance: $" + balanceProjection.getTotalBalance());
        
        // 5. Replay account state
        System.out.println("\n5. Replaying Account State:");
        BankAccount aliceAccount = replayService.replayAggregate("ACC001", BankAccount.class);
        System.out.println("Alice's reconstructed balance: $" + aliceAccount.getBalance());
        
        // 6. Event analysis
        System.out.println("\n6. Event Analysis:");
        List<Event> aliceEvents = replayService.getAggregateHistory("ACC001");
        System.out.println("Alice's account has " + aliceEvents.size() + " events:");
        aliceEvents.forEach(event -> 
            System.out.println("  " + event.getEventType() + " at " + event.getTimestamp()));
        
        Map<String, Integer> eventSummary = replayService.getEventTypeSummary();
        System.out.println("\nEvent type summary:");
        eventSummary.forEach((type, count) -> 
            System.out.println("  " + type + ": " + count));
        
        // 7. Time travel query
        System.out.println("\n7. Time Travel Query:");
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<Event> recentEvents = replayService.getEventsByTimeRange(oneHourAgo, LocalDateTime.now());
        System.out.println("Recent events: " + recentEvents.size());
    }
    
    public static void main(String[] args) {
        BankingSystemDemo demo = new BankingSystemDemo();
        demo.demonstrateEventSourcing();
    }
}
```

## Conclusion

The Event Sourcing Pattern provides a powerful way to store application state as a sequence of events. It enables complete audit trails, temporal queries, and reliable state reconstruction. While it introduces additional complexity, the benefits of having a complete history of all state changes make it invaluable for systems that require high auditability and the ability to analyze historical data. Event sourcing works particularly well with CQRS and domain-driven design, providing a solid foundation for complex, scalable applications.
