package ch.hearc.patterns.structural;

/**
 * Main class demonstrating Adapter pattern usage
 */
public class AdapterDemo {
    
    public static void main(String[] args) {
        // Creating the existing adaptee
        Adaptee adaptee = new ConcreteAdaptee();
        
        // Creating the adapter
        Target adapter = new Adapter(adaptee);
        
        // Using the client
        Client client = new Client();
        client.useTarget(adapter);
        
        // Direct demonstration
        System.out.println("\n--- Direct demonstration ---");
        adaptee.specificRequest();
        adapter.request();
    }
}
