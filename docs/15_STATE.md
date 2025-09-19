# State Pattern

## Overview

The **State Pattern** allows an object to alter its behavior when its internal state changes. The object will appear to change its class.

## Intent

- Allow an object to alter its behavior when its internal state changes
- Encapsulate state-specific behavior
- Eliminate large conditional statements
- Make state transitions explicit
- Ensure state consistency

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Context   │───▶│     State       │
│             │    │                 │
└─────────────┘    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │ ConcreteStateA  │
                    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │ ConcreteStateB  │
                    └─────────────────┘
```

## Participants

- **Context**: Maintains a reference to a ConcreteState object and delegates state-specific requests to the current state object
- **State**: Defines an interface for encapsulating the behavior associated with a particular state of the Context
- **ConcreteState**: Implements a behavior associated with a state of the Context

## Implementation

### State Interface

```java
public interface State {
    void handleRequest(Context context);
    void enter();
    void exit();
}
```

### Context

```java
public class Context {
    private State currentState;
    
    public Context() {
        // Set initial state
        currentState = new IdleState();
        currentState.enter();
    }
    
    public void setState(State state) {
        currentState.exit();
        currentState = state;
        currentState.enter();
    }
    
    public void request() {
        currentState.handleRequest(this);
    }
    
    public State getCurrentState() {
        return currentState;
    }
}
```

### Concrete States

```java
public class IdleState implements State {
    @Override
    public void handleRequest(Context context) {
        System.out.println("Idle state: Processing request...");
        context.setState(new ProcessingState());
    }
    
    @Override
    public void enter() {
        System.out.println("Entering Idle state");
    }
    
    @Override
    public void exit() {
        System.out.println("Exiting Idle state");
    }
}

public class ProcessingState implements State {
    @Override
    public void handleRequest(Context context) {
        System.out.println("Processing state: Request completed");
        context.setState(new CompletedState());
    }
    
    @Override
    public void enter() {
        System.out.println("Entering Processing state");
    }
    
    @Override
    public void exit() {
        System.out.println("Exiting Processing state");
    }
}

public class CompletedState implements State {
    @Override
    public void handleRequest(Context context) {
        System.out.println("Completed state: Resetting to idle");
        context.setState(new IdleState());
    }
    
    @Override
    public void enter() {
        System.out.println("Entering Completed state");
    }
    
    @Override
    public void exit() {
        System.out.println("Exiting Completed state");
    }
}
```

## Use Cases

### 1. Vending Machine

```java
public class VendingMachine {
    private State currentState;
    private int count;
    
    public VendingMachine(int count) {
        this.count = count;
        if (count > 0) {
            currentState = new NoQuarterState();
        } else {
            currentState = new SoldOutState();
        }
    }
    
    public void insertQuarter() {
        currentState.insertQuarter(this);
    }
    
    public void ejectQuarter() {
        currentState.ejectQuarter(this);
    }
    
    public void turnCrank() {
        currentState.turnCrank(this);
        currentState.dispense(this);
    }
    
    public void setState(State state) {
        currentState = state;
    }
    
    public void releaseBall() {
        System.out.println("A gumball comes rolling out the slot...");
        if (count != 0) {
            count = count - 1;
        }
    }
    
    public int getCount() {
        return count;
    }
}

public interface State {
    void insertQuarter(VendingMachine machine);
    void ejectQuarter(VendingMachine machine);
    void turnCrank(VendingMachine machine);
    void dispense(VendingMachine machine);
}

public class NoQuarterState implements State {
    @Override
    public void insertQuarter(VendingMachine machine) {
        System.out.println("You inserted a quarter");
        machine.setState(new HasQuarterState());
    }
    
    @Override
    public void ejectQuarter(VendingMachine machine) {
        System.out.println("You haven't inserted a quarter");
    }
    
    @Override
    public void turnCrank(VendingMachine machine) {
        System.out.println("You turned, but there's no quarter");
    }
    
    @Override
    public void dispense(VendingMachine machine) {
        System.out.println("You need to pay first");
    }
}
```

### 2. Order Processing System

```java
public class Order {
    private OrderState state;
    private String orderId;
    
    public Order(String orderId) {
        this.orderId = orderId;
        this.state = new PendingState();
    }
    
    public void process() {
        state.process(this);
    }
    
    public void ship() {
        state.ship(this);
    }
    
    public void deliver() {
        state.deliver(this);
    }
    
    public void cancel() {
        state.cancel(this);
    }
    
    public void setState(OrderState state) {
        this.state = state;
    }
    
    public String getOrderId() {
        return orderId;
    }
}

public interface OrderState {
    void process(Order order);
    void ship(Order order);
    void deliver(Order order);
    void cancel(Order order);
}

public class PendingState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("Processing order: " + order.getOrderId());
        order.setState(new ProcessingState());
    }
    
    @Override
    public void ship(Order order) {
        System.out.println("Cannot ship order that is not processed");
    }
    
    @Override
    public void deliver(Order order) {
        System.out.println("Cannot deliver order that is not shipped");
    }
    
    @Override
    public void cancel(Order order) {
        System.out.println("Cancelling order: " + order.getOrderId());
        order.setState(new CancelledState());
    }
}
```

### 3. Traffic Light System

```java
public class TrafficLight {
    private TrafficLightState state;
    
    public TrafficLight() {
        this.state = new RedState();
    }
    
    public void change() {
        state.change(this);
    }
    
    public void setState(TrafficLightState state) {
        this.state = state;
    }
    
    public void showSignal() {
        state.showSignal();
    }
}

public interface TrafficLightState {
    void change(TrafficLight light);
    void showSignal();
}

public class RedState implements TrafficLightState {
    @Override
    public void change(TrafficLight light) {
        System.out.println("Red -> Green");
        light.setState(new GreenState());
    }
    
    @Override
    public void showSignal() {
        System.out.println("RED LIGHT - STOP");
    }
}

public class GreenState implements TrafficLightState {
    @Override
    public void change(TrafficLight light) {
        System.out.println("Green -> Yellow");
        light.setState(new YellowState());
    }
    
    @Override
    public void showSignal() {
        System.out.println("GREEN LIGHT - GO");
    }
}

public class YellowState implements TrafficLightState {
    @Override
    public void change(TrafficLight light) {
        System.out.println("Yellow -> Red");
        light.setState(new RedState());
    }
    
    @Override
    public void showSignal() {
        System.out.println("YELLOW LIGHT - CAUTION");
    }
}
```

## Advanced Features

### 1. State History

```java
public class StateHistory {
    private Stack<State> history = new Stack<>();
    private Context context;
    
    public StateHistory(Context context) {
        this.context = context;
    }
    
    public void changeState(State newState) {
        history.push(context.getCurrentState());
        context.setState(newState);
    }
    
    public void undo() {
        if (!history.isEmpty()) {
            State previousState = history.pop();
            context.setState(previousState);
        }
    }
    
    public boolean canUndo() {
        return !history.isEmpty();
    }
}
```

### 2. State Transitions with Conditions

```java
public class ConditionalStateMachine {
    private Map<State, Map<String, State>> transitions = new HashMap<>();
    private State currentState;
    
    public void addTransition(State from, String condition, State to) {
        transitions.computeIfAbsent(from, k -> new HashMap<>()).put(condition, to);
    }
    
    public void transition(String condition) {
        Map<String, State> possibleTransitions = transitions.get(currentState);
        if (possibleTransitions != null && possibleTransitions.containsKey(condition)) {
            currentState = possibleTransitions.get(condition);
        }
    }
    
    public void setCurrentState(State state) {
        currentState = state;
    }
    
    public State getCurrentState() {
        return currentState;
    }
}
```

### 3. State Observers

```java
public interface StateObserver {
    void onStateChanged(State oldState, State newState);
}

public class ObservableContext extends Context {
    private List<StateObserver> observers = new ArrayList<>();
    
    public void addObserver(StateObserver observer) {
        observers.add(observer);
    }
    
    public void removeObserver(StateObserver observer) {
        observers.remove(observer);
    }
    
    @Override
    public void setState(State state) {
        State oldState = getCurrentState();
        super.setState(state);
        notifyObservers(oldState, state);
    }
    
    private void notifyObservers(State oldState, State newState) {
        for (StateObserver observer : observers) {
            observer.onStateChanged(oldState, newState);
        }
    }
}
```

## Benefits

1. **Eliminates Conditional Logic**: Replaces large if-else statements with state objects
2. **Encapsulates State-Specific Behavior**: Each state encapsulates its own behavior
3. **Makes State Transitions Explicit**: State changes are clear and visible
4. **Improves Maintainability**: Easy to add new states without modifying existing code
5. **Ensures State Consistency**: Prevents invalid state transitions
6. **Supports Open/Closed Principle**: Open for extension, closed for modification

## Drawbacks

1. **Complexity**: Can add complexity for simple state machines
2. **Memory Usage**: Each state object consumes memory
3. **Overhead**: Additional indirection layer
4. **State Explosion**: Can lead to many state classes for complex systems

## Related Patterns

- **Strategy**: Similar structure but different intent (behavior vs. state)
- **Command**: Can be used to encapsulate state transitions
- **Observer**: Can notify observers of state changes
- **Memento**: Can store and restore state

## Best Practices

1. **Keep States Simple**: Each state should have a single responsibility
2. **Use State Transitions**: Make state changes explicit and controlled
3. **Consider State History**: Implement undo/redo if needed
4. **Validate Transitions**: Ensure only valid state transitions are allowed
5. **Use State Observers**: Notify interested parties of state changes

## Example: Document Editor

```java
public class Document {
    private DocumentState state;
    private String content;
    
    public Document() {
        this.state = new DraftState();
        this.content = "";
    }
    
    public void write(String text) {
        state.write(this, text);
    }
    
    public void review() {
        state.review(this);
    }
    
    public void publish() {
        state.publish(this);
    }
    
    public void setState(DocumentState state) {
        this.state = state;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getContent() {
        return content;
    }
}

public interface DocumentState {
    void write(Document document, String text);
    void review(Document document);
    void publish(Document document);
}

public class DraftState implements DocumentState {
    @Override
    public void write(Document document, String text) {
        document.setContent(document.getContent() + text);
        System.out.println("Content added to draft");
    }
    
    @Override
    public void review(Document document) {
        System.out.println("Moving document to review");
        document.setState(new ReviewState());
    }
    
    @Override
    public void publish(Document document) {
        System.out.println("Cannot publish draft document");
    }
}

public class ReviewState implements DocumentState {
    @Override
    public void write(Document document, String text) {
        System.out.println("Cannot modify document under review");
    }
    
    @Override
    public void review(Document document) {
        System.out.println("Document is already under review");
    }
    
    @Override
    public void publish(Document document) {
        System.out.println("Publishing document");
        document.setState(new PublishedState());
    }
}

public class PublishedState implements DocumentState {
    @Override
    public void write(Document document, String text) {
        System.out.println("Cannot modify published document");
    }
    
    @Override
    public void review(Document document) {
        System.out.println("Cannot review published document");
    }
    
    @Override
    public void publish(Document document) {
        System.out.println("Document is already published");
    }
}
```

## Conclusion

The State Pattern is essential for managing complex state-dependent behavior in objects. It's particularly useful in systems with multiple states and complex state transitions, such as workflow engines, game state management, and business process modeling.
