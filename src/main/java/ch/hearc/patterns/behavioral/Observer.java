package ch.hearc.patterns.behavioral;

import java.util.List;
import java.util.ArrayList;

/**
 * Observer Pattern - Defines a one-to-many dependency between objects
 * 
 * Motivation:
 * - Automatically notify objects when the state of an object changes
 * - Decouple observing objects from observed objects
 * - Allow flexible communication between objects
 * 
 * Usage:
 * - Event systems
 * - User interfaces (MVC)
 * - Monitoring and logging
 */

// Observer interface
interface Observer {
    void update(String message);
    String getName();
}

// Subject interface (Observable)
interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(String message);
}

// Concrete implementation of Subject
class ConcreteSubject implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String state;
    
    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("Observer " + observer.getName() + " attached");
        }
    }
    
    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
        System.out.println("Observer " + observer.getName() + " detached");
    }
    
    @Override
    public void notifyObservers(String message) {
        System.out.println("Notifying " + observers.size() + " observers");
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
    
    public void setState(String state) {
        this.state = state;
        System.out.println("State changed to: " + state);
        notifyObservers("New state: " + state);
    }
    
    public String getState() {
        return state;
    }
}

// Concrete implementations of Observers
class ConcreteObserverA implements Observer {
    private String name;
    
    public ConcreteObserverA(String name) {
        this.name = name;
    }
    
    @Override
    public void update(String message) {
        System.out.println(name + " received: " + message);
    }
    
    @Override
    public String getName() {
        return name;
    }
}

class ConcreteObserverB implements Observer {
    private String name;
    
    public ConcreteObserverB(String name) {
        this.name = name;
    }
    
    @Override
    public void update(String message) {
        System.out.println(name + " processes: " + message);
    }
    
    @Override
    public String getName() {
        return name;
    }
}

