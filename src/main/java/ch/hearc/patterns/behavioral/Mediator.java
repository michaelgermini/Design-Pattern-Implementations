package ch.hearc.patterns.behavioral;

import java.util.List;
import java.util.ArrayList;

/**
 * Mediator Pattern - Define an object that encapsulates how a set of objects interact
 * 
 * Motivation:
 * - Reduce coupling between objects
 * - Centralize complex interactions
 * - Simplify object communication
 * - Support object reuse
 * 
 * Usage:
 * - GUI frameworks
 * - Air traffic control systems
 * - Chat applications
 * - Workflow management
 */

// Mediator interface
interface Mediator {
    void notify(Colleague colleague, String event);

}

// Abstract colleague
abstract class Colleague {
    protected Mediator mediator;
    
    public void setMediator(Mediator mediator) {
        this.mediator = mediator;
    }
    
    public abstract void send(String message);
    public abstract void receive(String message);

}

// Concrete colleagues
class User extends Colleague {
    private String name;
    
    public User(String name) {
        this.name = name;

}
    
    @Override
    public void send(String message) {
        System.out.println(name + " sends: " + message);
        mediator.notify(this, "SEND:" + message);

}
    
    @Override
    public void receive(String message) {
        System.out.println(name + " receives: " + message);

}
    
    public String getName() {
        return name;

}

}

// Chat room mediator
class ChatRoom implements Mediator {
    private List<User> users;
    
    public ChatRoom() {
        this.users = new ArrayList<>();

}
    
    public void addUser(User user) {
        users.add(user);
        user.setMediator(this);
        System.out.println(user.getName() + " joined the chat room");

}
    
    public void removeUser(User user) {
        users.remove(user);
        System.out.println(user.getName() + " left the chat room");

}
    
    @Override
    public void notify(Colleague colleague, String event) {
        if (event.startsWith("SEND:")) {
            String message = event.substring(5);
            broadcastMessage((User) colleague, message);

}

}
    
    private void broadcastMessage(User sender, String message) {
        for (User user : users) {
            if (user != sender) {
                user.receive(sender.getName() + ": " + message);

}

}

}

}

// Advanced Mediator: Air Traffic Control
interface Aircraft {
    void requestLanding();
    void requestTakeoff();
    void reportPosition(int altitude, int heading);
    String getFlightNumber();
    int getAltitude();
    int getHeading();

}

class Airplane implements Aircraft {
    private String flightNumber;
    private int altitude;
    private int heading;
    private AirTrafficControl atc;
    
    public Airplane(String flightNumber, AirTrafficControl atc) {
        this.flightNumber = flightNumber;
        this.atc = atc;
        this.altitude = 0;
        this.heading = 0;
        atc.registerAircraft(this);

}
    
    @Override
    public void requestLanding() {
        System.out.println(flightNumber + " requests landing clearance");
        atc.handleLandingRequest(this);

}
    
    @Override
    public void requestTakeoff() {
        System.out.println(flightNumber + " requests takeoff clearance");
        atc.handleTakeoffRequest(this);

}
    
    @Override
    public void reportPosition(int altitude, int heading) {
        this.altitude = altitude;
        this.heading = heading;
        System.out.println(flightNumber + " reports: altitude=" + altitude + ", heading=" + heading);
        atc.handlePositionReport(this);

}
    
    @Override
    public String getFlightNumber() {
        return flightNumber;

}
    
    @Override
    public int getAltitude() {
        return altitude;

}
    
    @Override
    public int getHeading() {
        return heading;

}
    
    public void receiveClearance(String clearance) {
        System.out.println(flightNumber + " receives clearance: " + clearance);

}

}

class AirTrafficControl implements Mediator {
    private List<Aircraft> aircraft;
    private boolean runwayOccupied;
    
    public AirTrafficControl() {
        this.aircraft = new ArrayList<>();
        this.runwayOccupied = false;

}
    
    public void registerAircraft(Aircraft aircraft) {
        this.aircraft.add(aircraft);
        System.out.println("ATC: " + aircraft.getFlightNumber() + " registered");

}
    
    @Override
    public void notify(Colleague colleague, String event) {
        // Handle different types of events
        if (colleague instanceof Airplane) {
            Airplane airplane = (Airplane) colleague;
            System.out.println("ATC: Processing request from " + airplane.getFlightNumber());

}

}
    
    public void handleLandingRequest(Aircraft aircraft) {
        if (!runwayOccupied) {
            runwayOccupied = true;
            ((Airplane) aircraft).receiveClearance("Cleared to land");
            System.out.println("ATC: Runway now occupied by " + aircraft.getFlightNumber());

} else {
            ((Airplane) aircraft).receiveClearance("Hold pattern - runway occupied");

}

}
    
    public void handleTakeoffRequest(Aircraft aircraft) {
        if (!runwayOccupied) {
            runwayOccupied = true;
            ((Airplane) aircraft).receiveClearance("Cleared for takeoff");
            System.out.println("ATC: " + aircraft.getFlightNumber() + " taking off");

} else {
            ((Airplane) aircraft).receiveClearance("Hold - runway occupied");

}

}
    
    public void handlePositionReport(Aircraft aircraft) {
        // Check for potential conflicts
        for (Aircraft other : aircraft) {
            if (other != aircraft && 
                Math.abs(other.getAltitude() - aircraft.getAltitude()) < 1000 &&
                Math.abs(other.getHeading() - aircraft.getHeading()) < 10) {
                System.out.println("ATC: WARNING - Potential conflict between " + 
                                 aircraft.getFlightNumber() + " and " + other.getFlightNumber());

}

}

}
    
    public void clearRunway() {
        runwayOccupied = false;
        System.out.println("ATC: Runway cleared");

}

}

// GUI Mediator Example
interface GUIComponent {
    void setEnabled(boolean enabled);
    void setVisible(boolean visible);
    String getValue();
    void setValue(String value);

}

class TextField implements GUIComponent {
    private String value;
    private boolean enabled;
    private boolean visible;
    private GUIMediator mediator;
    
    public TextField(GUIMediator mediator) {
        this.mediator = mediator;
        this.enabled = true;
        this.visible = true;
        mediator.registerComponent(this);

}
    
    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        System.out.println("TextField: " + (enabled ? "enabled" : "disabled"));

}
    
    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
        System.out.println("TextField: " + (visible ? "visible" : "hidden"));

}
    
    @Override
    public String getValue() {
        return value;

}
    
    @Override
    public void setValue(String value) {
        this.value = value;
        System.out.println("TextField: value set to '" + value + "'");
        mediator.notify(this, "TEXT_CHANGED");

}

}

class Button implements GUIComponent {
    private String value;
    private boolean enabled;
    private boolean visible;
    private GUIMediator mediator;
    
    public Button(String text, GUIMediator mediator) {
        this.value = text;
        this.mediator = mediator;
        this.enabled = true;
        this.visible = true;
        mediator.registerComponent(this);

}
    
    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        System.out.println("Button '" + value + "': " + (enabled ? "enabled" : "disabled"));

}
    
    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
        System.out.println("Button '" + value + "': " + (visible ? "visible" : "hidden"));

}
    
    @Override
    public String getValue() {
        return value;

}
    
    @Override
    public void setValue(String value) {
        this.value = value;
        System.out.println("Button: text changed to '" + value + "'");

}
    
    public void click() {
        System.out.println("Button '" + value + "' clicked");
        mediator.notify(this, "BUTTON_CLICKED");

}

}

class GUIMediator implements Mediator {
    private List<GUIComponent> components;
    private TextField textField;
    private Button submitButton;
    private Button clearButton;
    
    public GUIMediator() {
        this.components = new ArrayList<>();

}
    
    public void registerComponent(GUIComponent component) {
        components.add(component);

}
    
    public void setTextField(TextField textField) {
        this.textField = textField;

}
    
    public void setSubmitButton(Button submitButton) {
        this.submitButton = submitButton;

}
    
    public void setClearButton(Button clearButton) {
        this.clearButton = clearButton;

}
    
    @Override
    public void notify(Colleague colleague, String event) {
        if (colleague instanceof TextField && "TEXT_CHANGED".equals(event)) {
            handleTextChanged();

} else if (colleague instanceof Button && "BUTTON_CLICKED".equals(event)) {
            Button button = (Button) colleague;
            if ("Submit".equals(button.getValue())) {
                handleSubmitClicked();

} else if ("Clear".equals(button.getValue())) {
                handleClearClicked();

}

}

}
    
    private void handleTextChanged() {
        String text = textField.getValue();
        boolean hasText = text != null && !text.trim().isEmpty();
        submitButton.setEnabled(hasText);
        System.out.println("GUI Mediator: Submit button " + (hasText ? "enabled" : "disabled"));

}
    
    private void handleSubmitClicked() {
        System.out.println("GUI Mediator: Processing submit with text: '" + textField.getValue() + "'");
        // Process the form submission

}
    
    private void handleClearClicked() {
        textField.setValue("");
        submitButton.setEnabled(false);
        System.out.println("GUI Mediator: Form cleared");

}

}

/**
 * Main class demonstrating Mediator pattern usage
 */
class MediatorDemo {
    
    public static void main(String[] args) {
        System.out.println("[MEDIATOR] MEDIATOR PATTERN DEMONSTRATION");
        System.out.println("=================================\n");
        
        // Chat Room Example
        System.out.println("1. CHAT ROOM MEDIATOR:");
        ChatRoom chatRoom = new ChatRoom();
        
        User alice = new User("Alice");
        User bob = new User("Bob");
        User charlie = new User("Charlie");
        
        chatRoom.addUser(alice);
        chatRoom.addUser(bob);
        chatRoom.addUser(charlie);
        
        System.out.println("\nChat conversation:");
        alice.send("Hello everyone!");
        bob.send("Hi Alice!");
        charlie.send("Good morning!");
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Air Traffic Control Example
        System.out.println("2. AIR TRAFFIC CONTROL MEDIATOR:");
        AirTrafficControl atc = new AirTrafficControl();
        
        Airplane flight1 = new Airplane("FL001", atc);
        Airplane flight2 = new Airplane("FL002", atc);
        Airplane flight3 = new Airplane("FL003", atc);
        
        System.out.println("\nAir traffic operations:");
        flight1.requestLanding();
        flight2.requestLanding();
        flight1.reportPosition(5000, 180);
        flight2.reportPosition(6000, 180);
        atc.clearRunway();
        flight3.requestTakeoff();
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // GUI Mediator Example
        System.out.println("3. GUI MEDIATOR:");
        GUIMediator guiMediator = new GUIMediator();
        
        TextField textField = new TextField(guiMediator);
        Button submitButton = new Button("Submit", guiMediator);
        Button clearButton = new Button("Clear", guiMediator);
        
        guiMediator.setTextField(textField);
        guiMediator.setSubmitButton(submitButton);
        guiMediator.setClearButton(clearButton);
        
        System.out.println("\nGUI interactions:");
        textField.setValue("Hello World");
        submitButton.click();
        clearButton.click();
        textField.setValue("New text");
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Performance comparison
        System.out.println("4. COUPLING COMPARISON:");
        
        System.out.println("Without Mediator (tight coupling):");
        System.out.println("- Each object needs direct references to all others");
        System.out.println("- Changes in one object affect many others");
        System.out.println("- Difficult to reuse objects");
        System.out.println("- Complex interaction logic scattered");
        
        System.out.println("\nWith Mediator (loose coupling):");
        System.out.println("- Objects only know about the mediator");
        System.out.println("- Changes isolated to mediator");
        System.out.println("- Objects can be reused easily");
        System.out.println("- Centralized interaction logic");
        
        System.out.println("\n[SUCCESS] Mediator pattern demonstration completed!");
        System.out.println("\nKey benefits:");
        System.out.println("• Reduces coupling between objects");
        System.out.println("• Centralizes complex interactions");
        System.out.println("• Simplifies object communication");
        System.out.println("• Supports object reuse");
        System.out.println("• Makes system easier to maintain");

}

}
