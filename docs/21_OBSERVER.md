# Observer Pattern

## Overview

The **Observer Pattern** defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.

## Intent

- Define a one-to-many dependency between objects
- Notify multiple objects when a subject's state changes
- Maintain loose coupling between subject and observers
- Support broadcast communication
- Enable event-driven programming

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Subject   │───▶│    Observer     │
│             │    │                 │
└─────────────┘    └─────────────────┘
       │                    │
       │                    │
┌─────────────┐    ┌─────────────────┐
│ConcreteSubject│  │ ConcreteObserver│
└─────────────┘    └─────────────────┘
```

## Implementation

### Observer Interface
```java
public interface Observer {
    void update(String message);
    void update(Subject subject);
}
```

### Subject Interface
```java
public interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers();
    void notifyObservers(String message);
}
```

### Concrete Subject
```java
public class NewsAgency implements Subject {
    private List<Observer> observers;
    private String news;
    
    public NewsAgency() {
        this.observers = new ArrayList<>();
    }
    
    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(this);
        }
    }
    
    @Override
    public void notifyObservers(String message) {
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
    
    public void setNews(String news) {
        this.news = news;
        System.out.println("News Agency: " + news);
        notifyObservers();
    }
    
    public String getNews() {
        return news;
    }
}
```

## Benefits

1. **Loose Coupling**: Subject and observers are loosely coupled
2. **Extensibility**: Easy to add new observers without modifying subject
3. **Broadcast Communication**: One-to-many communication pattern
4. **Event-Driven**: Supports event-driven programming
5. **Real-time Updates**: Immediate notification of state changes

## Use Cases

- GUI event handling
- Stock market monitoring
- Weather station updates
- Chat applications
- E-commerce order tracking

## Conclusion

The Observer Pattern is essential for implementing event-driven systems and maintaining loose coupling between components.
