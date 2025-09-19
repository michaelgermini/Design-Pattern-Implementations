# Mediator Pattern

## Overview

The **Mediator Pattern** defines an object that encapsulates how a set of objects interact. Mediator promotes loose coupling by keeping objects from referring to each other explicitly, and it lets you vary their interaction independently.

## Intent

- Define an object that encapsulates how a set of objects interact
- Promote loose coupling between objects
- Centralize complex communications and control logic
- Allow objects to interact without knowing each other's identities
- Simplify object protocols

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│  Colleague1 │───▶│    Mediator     │◀───│  Colleague2 │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                           │
                    ┌─────────────────┐
                    │ ConcreteMediator│
                    └─────────────────┘
```

## Participants

- **Mediator**: Defines an interface for communicating with Colleague objects
- **ConcreteMediator**: Implements cooperative behavior by coordinating Colleague objects
- **Colleague**: Each Colleague class knows its Mediator object and communicates with other colleagues only through its mediator

## Implementation

### Mediator Interface

```java
public interface Mediator {
    void send(String message, Colleague colleague);
    void addColleague(Colleague colleague);
}
```

### Colleague Abstract Class

```java
public abstract class Colleague {
    protected Mediator mediator;
    protected String name;
    
    public Colleague(Mediator mediator, String name) {
        this.mediator = mediator;
        this.name = name;
    }
    
    public void send(String message) {
        mediator.send(message, this);
    }
    
    public abstract void receive(String message);
    
    public String getName() {
        return name;
    }
}
```

### Concrete Mediator

```java
public class ChatRoom implements Mediator {
    private List<Colleague> colleagues;
    
    public ChatRoom() {
        this.colleagues = new ArrayList<>();
    }
    
    @Override
    public void addColleague(Colleague colleague) {
        colleagues.add(colleague);
    }
    
    @Override
    public void send(String message, Colleague sender) {
        for (Colleague colleague : colleagues) {
            if (colleague != sender) {
                colleague.receive(message);
            }
        }
    }
}
```

### Concrete Colleagues

```java
public class User extends Colleague {
    
    public User(Mediator mediator, String name) {
        super(mediator, name);
    }
    
    @Override
    public void receive(String message) {
        System.out.println(name + " received: " + message);
    }
    
    public void sendMessage(String message) {
        System.out.println(name + " sends: " + message);
        send(message);
    }
}
```

## Use Cases

### 1. Air Traffic Control System

```java
public interface AirTrafficControl {
    void requestLanding(Aircraft aircraft);
    void requestTakeoff(Aircraft aircraft);
    void reportPosition(Aircraft aircraft, Position position);
    void registerAircraft(Aircraft aircraft);
}

public class AirTrafficControlTower implements AirTrafficControl {
    private List<Aircraft> aircraft;
    private Runway runway;
    
    public AirTrafficControlTower() {
        this.aircraft = new ArrayList<>();
        this.runway = new Runway();
    }
    
    @Override
    public void registerAircraft(Aircraft aircraft) {
        this.aircraft.add(aircraft);
    }
    
    @Override
    public void requestLanding(Aircraft aircraft) {
        if (runway.isAvailable()) {
            runway.occupy();
            aircraft.receiveLandingPermission();
        } else {
            aircraft.receiveLandingDenial();
        }
    }
    
    @Override
    public void requestTakeoff(Aircraft aircraft) {
        if (runway.isAvailable()) {
            runway.occupy();
            aircraft.receiveTakeoffPermission();
        } else {
            aircraft.receiveTakeoffDenial();
        }
    }
    
    @Override
    public void reportPosition(Aircraft aircraft, Position position) {
        // Check for conflicts with other aircraft
        for (Aircraft other : aircraft) {
            if (other != aircraft && other.getPosition().isNear(position)) {
                aircraft.receiveCollisionWarning(other);
            }
        }
    }
}

public abstract class Aircraft {
    protected AirTrafficControl atc;
    protected String callSign;
    protected Position position;
    
    public Aircraft(AirTrafficControl atc, String callSign) {
        this.atc = atc;
        this.callSign = callSign;
        atc.registerAircraft(this);
    }
    
    public void requestLanding() {
        atc.requestLanding(this);
    }
    
    public void requestTakeoff() {
        atc.requestTakeoff(this);
    }
    
    public void reportPosition(Position position) {
        this.position = position;
        atc.reportPosition(this, position);
    }
    
    public abstract void receiveLandingPermission();
    public abstract void receiveLandingDenial();
    public abstract void receiveTakeoffPermission();
    public abstract void receiveTakeoffDenial();
    public abstract void receiveCollisionWarning(Aircraft other);
    
    public Position getPosition() {
        return position;
    }
    
    public String getCallSign() {
        return callSign;
    }
}
```

### 2. GUI Component Interaction

```java
public interface DialogMediator {
    void buttonClicked(String buttonName);
    void textChanged(String text);
    void checkboxChanged(String checkboxName, boolean checked);
    void registerComponent(Component component);
}

public class LoginDialog implements DialogMediator {
    private Button loginButton;
    private Button cancelButton;
    private TextField usernameField;
    private TextField passwordField;
    private CheckBox rememberMeCheckbox;
    
    public LoginDialog() {
        // Initialize components
        loginButton = new Button("Login", this);
        cancelButton = new Button("Cancel", this);
        usernameField = new TextField("Username", this);
        passwordField = new TextField("Password", this);
        rememberMeCheckbox = new CheckBox("Remember Me", this);
        
        // Register components
        registerComponent(loginButton);
        registerComponent(cancelButton);
        registerComponent(usernameField);
        registerComponent(passwordField);
        registerComponent(rememberMeCheckbox);
        
        // Initial state
        updateLoginButtonState();
    }
    
    @Override
    public void buttonClicked(String buttonName) {
        if ("Login".equals(buttonName)) {
            performLogin();
        } else if ("Cancel".equals(buttonName)) {
            closeDialog();
        }
    }
    
    @Override
    public void textChanged(String text) {
        updateLoginButtonState();
    }
    
    @Override
    public void checkboxChanged(String checkboxName, boolean checked) {
        if ("Remember Me".equals(checkboxName)) {
            // Handle remember me logic
        }
    }
    
    @Override
    public void registerComponent(Component component) {
        // Component registration logic
    }
    
    private void updateLoginButtonState() {
        boolean canLogin = !usernameField.getText().isEmpty() && 
                          !passwordField.getText().isEmpty();
        loginButton.setEnabled(canLogin);
    }
    
    private void performLogin() {
        // Login logic
        System.out.println("Performing login...");
    }
    
    private void closeDialog() {
        System.out.println("Closing dialog...");
    }
}

public abstract class Component {
    protected DialogMediator mediator;
    protected String name;
    
    public Component(String name, DialogMediator mediator) {
        this.name = name;
        this.mediator = mediator;
    }
    
    public abstract void setEnabled(boolean enabled);
    public abstract String getText();
}

public class Button extends Component {
    private boolean enabled = true;
    
    public Button(String name, DialogMediator mediator) {
        super(name, mediator);
    }
    
    public void click() {
        mediator.buttonClicked(name);
    }
    
    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public String getText() {
        return name;
    }
}
```

### 3. Stock Trading System

```java
public interface TradingMediator {
    void placeBuyOrder(Trader trader, String symbol, int quantity, double price);
    void placeSellOrder(Trader trader, String symbol, int quantity, double price);
    void registerTrader(Trader trader);
    void updatePrice(String symbol, double price);
}

public class StockExchange implements TradingMediator {
    private Map<String, Trader> traders;
    private Map<String, List<Order>> buyOrders;
    private Map<String, List<Order>> sellOrders;
    private Map<String, Double> currentPrices;
    
    public StockExchange() {
        this.traders = new HashMap<>();
        this.buyOrders = new HashMap<>();
        this.sellOrders = new HashMap<>();
        this.currentPrices = new HashMap<>();
    }
    
    @Override
    public void registerTrader(Trader trader) {
        traders.put(trader.getName(), trader);
    }
    
    @Override
    public void placeBuyOrder(Trader trader, String symbol, int quantity, double price) {
        Order order = new Order(trader, symbol, quantity, price, OrderType.BUY);
        buyOrders.computeIfAbsent(symbol, k -> new ArrayList<>()).add(order);
        matchOrders(symbol);
    }
    
    @Override
    public void placeSellOrder(Trader trader, String symbol, int quantity, double price) {
        Order order = new Order(trader, symbol, quantity, price, OrderType.SELL);
        sellOrders.computeIfAbsent(symbol, k -> new ArrayList<>()).add(order);
        matchOrders(symbol);
    }
    
    @Override
    public void updatePrice(String symbol, double price) {
        currentPrices.put(symbol, price);
        notifyTraders(symbol, price);
    }
    
    private void matchOrders(String symbol) {
        List<Order> buys = buyOrders.getOrDefault(symbol, new ArrayList<>());
        List<Order> sells = sellOrders.getOrDefault(symbol, new ArrayList<>());
        
        // Simple matching logic
        for (Order buy : buys) {
            for (Order sell : sells) {
                if (buy.getPrice() >= sell.getPrice() && 
                    buy.getQuantity() > 0 && sell.getQuantity() > 0) {
                    executeTrade(buy, sell);
                }
            }
        }
    }
    
    private void executeTrade(Order buy, Order sell) {
        int quantity = Math.min(buy.getQuantity(), sell.getQuantity());
        double price = sell.getPrice(); // Market price
        
        buy.getTrader().receiveTradeExecution(buy.getSymbol(), quantity, price, OrderType.BUY);
        sell.getTrader().receiveTradeExecution(sell.getSymbol(), quantity, price, OrderType.SELL);
        
        buy.setQuantity(buy.getQuantity() - quantity);
        sell.setQuantity(sell.getQuantity() - quantity);
    }
    
    private void notifyTraders(String symbol, double price) {
        for (Trader trader : traders.values()) {
            trader.receivePriceUpdate(symbol, price);
        }
    }
}
```

## Advanced Features

### 1. Event-Driven Mediator

```java
public class EventMediator {
    private Map<Class<?>, List<EventHandler>> eventHandlers;
    
    public EventMediator() {
        this.eventHandlers = new HashMap<>();
    }
    
    public <T> void subscribe(Class<T> eventType, EventHandler<T> handler) {
        eventHandlers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler);
    }
    
    public <T> void publish(T event) {
        List<EventHandler> handlers = eventHandlers.get(event.getClass());
        if (handlers != null) {
            for (EventHandler handler : handlers) {
                handler.handle(event);
            }
        }
    }
}

public interface EventHandler<T> {
    void handle(T event);
}

// Usage
public class OrderPlacedEvent {
    private String symbol;
    private int quantity;
    private double price;
    
    // Constructor, getters, setters
}

public class OrderEventHandler implements EventHandler<OrderPlacedEvent> {
    @Override
    public void handle(OrderPlacedEvent event) {
        System.out.println("Order placed: " + event.getSymbol());
    }
}
```

### 2. Hierarchical Mediator

```java
public abstract class HierarchicalMediator implements Mediator {
    protected Mediator parent;
    protected List<Mediator> children;
    
    public HierarchicalMediator(Mediator parent) {
        this.parent = parent;
        this.children = new ArrayList<>();
    }
    
    public void addChild(Mediator child) {
        children.add(child);
    }
    
    @Override
    public void send(String message, Colleague colleague) {
        // Handle locally first
        handleLocally(message, colleague);
        
        // Forward to parent if needed
        if (parent != null && shouldForwardToParent(message)) {
            parent.send(message, colleague);
        }
        
        // Forward to children if needed
        if (shouldForwardToChildren(message)) {
            for (Mediator child : children) {
                child.send(message, colleague);
            }
        }
    }
    
    protected abstract void handleLocally(String message, Colleague colleague);
    protected abstract boolean shouldForwardToParent(String message);
    protected abstract boolean shouldForwardToChildren(String message);
}
```

### 3. Asynchronous Mediator

```java
public class AsyncMediator implements Mediator {
    private ExecutorService executor;
    private List<Colleague> colleagues;
    
    public AsyncMediator() {
        this.executor = Executors.newFixedThreadPool(4);
        this.colleagues = new ArrayList<>();
    }
    
    @Override
    public void send(String message, Colleague sender) {
        for (Colleague colleague : colleagues) {
            if (colleague != sender) {
                executor.submit(() -> colleague.receive(message));
            }
        }
    }
    
    @Override
    public void addColleague(Colleague colleague) {
        colleagues.add(colleague);
    }
    
    public void shutdown() {
        executor.shutdown();
    }
}
```

## Benefits

1. **Loose Coupling**: Reduces coupling between colleagues
2. **Centralized Control**: Centralizes complex interaction logic
3. **Simplified Protocols**: Simplifies object protocols
4. **Reusability**: Mediator can be reused with different colleagues
5. **Maintainability**: Easier to maintain and modify interaction logic
6. **Testability**: Easier to test individual components

## Drawbacks

1. **Complexity**: Can become complex with many colleagues
2. **Single Point of Failure**: Mediator becomes a bottleneck
3. **Performance**: May impact performance with many interactions
4. **Tight Coupling to Mediator**: Colleagues become dependent on mediator

## Related Patterns

- **Observer**: Can be used to notify colleagues of changes
- **Command**: Can encapsulate mediator operations
- **Facade**: Similar intent but different scope
- **Chain of Responsibility**: Alternative approach to handling requests

## Best Practices

1. **Keep Mediators Simple**: Avoid complex logic in mediators
2. **Use Events**: Consider event-driven approach for complex interactions
3. **Limit Colleagues**: Don't have too many colleagues per mediator
4. **Document Interactions**: Clearly document interaction protocols
5. **Consider Performance**: Monitor mediator performance impact

## Example: Smart Home System

```java
public interface SmartHomeMediator {
    void turnOnLight(String room);
    void turnOffLight(String room);
    void setTemperature(double temperature);
    void lockDoor(String door);
    void unlockDoor(String door);
    void registerDevice(Device device);
}

public class SmartHomeController implements SmartHomeMediator {
    private Map<String, Device> devices;
    
    public SmartHomeController() {
        this.devices = new HashMap<>();
    }
    
    @Override
    public void registerDevice(Device device) {
        devices.put(device.getName(), device);
    }
    
    @Override
    public void turnOnLight(String room) {
        Device light = devices.get(room + "_light");
        if (light != null) {
            light.turnOn();
            // Notify other devices
            notifyDevices("Light turned on in " + room);
        }
    }
    
    @Override
    public void turnOffLight(String room) {
        Device light = devices.get(room + "_light");
        if (light != null) {
            light.turnOff();
            notifyDevices("Light turned off in " + room);
        }
    }
    
    @Override
    public void setTemperature(double temperature) {
        Device thermostat = devices.get("thermostat");
        if (thermostat != null) {
            thermostat.setValue(temperature);
            notifyDevices("Temperature set to " + temperature);
        }
    }
    
    @Override
    public void lockDoor(String door) {
        Device doorLock = devices.get(door + "_lock");
        if (doorLock != null) {
            doorLock.lock();
            notifyDevices("Door " + door + " locked");
        }
    }
    
    @Override
    public void unlockDoor(String door) {
        Device doorLock = devices.get(door + "_lock");
        if (doorLock != null) {
            doorLock.unlock();
            notifyDevices("Door " + door + " unlocked");
        }
    }
    
    private void notifyDevices(String message) {
        for (Device device : devices.values()) {
            device.receiveNotification(message);
        }
    }
}

public abstract class Device {
    protected SmartHomeMediator mediator;
    protected String name;
    
    public Device(SmartHomeMediator mediator, String name) {
        this.mediator = mediator;
        this.name = name;
        mediator.registerDevice(this);
    }
    
    public abstract void turnOn();
    public abstract void turnOff();
    public abstract void setValue(double value);
    public abstract void lock();
    public abstract void unlock();
    public abstract void receiveNotification(String message);
    
    public String getName() {
        return name;
    }
}
```

## Conclusion

The Mediator Pattern is essential for managing complex interactions between objects while maintaining loose coupling. It's particularly useful in GUI frameworks, distributed systems, and any scenario where you need to coordinate multiple objects without creating tight dependencies between them.
