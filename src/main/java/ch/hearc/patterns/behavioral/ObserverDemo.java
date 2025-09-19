package ch.hearc.patterns.behavioral;

/**
 * Main class demonstrating Observer pattern usage
 */
public class ObserverDemo {
    
    public static void main(String[] args) {
        // Creating the subject
        ConcreteSubject subject = new ConcreteSubject();
        
        // Creating the observers
        Observer observer1 = new ConcreteObserverA("Observer A");
        Observer observer2 = new ConcreteObserverB("Observer B");
        Observer observer3 = new ConcreteObserverA("Observer C");
        
        // Attaching observers
        subject.attach(observer1);
        subject.attach(observer2);
        subject.attach(observer3);
        
        // State change - automatic notification
        System.out.println("\n--- First state change ---");
        subject.setState("ACTIVE");
        
        // Detaching an observer
        System.out.println("\n--- Detaching an observer ---");
        subject.detach(observer2);
        
        // New state change
        System.out.println("\n--- Second state change ---");
        subject.setState("INACTIVE");
        
        // Reattaching an observer
        System.out.println("\n--- Reattaching an observer ---");
        subject.attach(observer2);
        
        // Final state change
        System.out.println("\n--- Third state change ---");
        subject.setState("MAINTENANCE");
    }
}
