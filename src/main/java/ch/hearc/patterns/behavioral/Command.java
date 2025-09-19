package ch.hearc.patterns.behavioral;

import java.util.Stack;

/**
 * Command Pattern
 * 
 * Encapsulate a request as an object, allowing you to parameterize clients
 * with different requests, queue operations, and support undo operations.
 * 
 * Use cases:
 * - GUI button actions
 * - Undo/redo systems
 * - Macro recording
 * - Job queues
 * - Smart home automation
 */
public class Command {
    
    // Command interface
    interface CommandInterface {
        void execute();
        void undo();
        String getDescription();
    }
    
    // Receiver classes
    static class Light {
        private String location;
        private boolean isOn = false;
        
        public Light(String location) {
            this.location = location;
        }
        
        public void turnOn() {
            isOn = true;
            System.out.println(location + " light is ON");
        }
        
        public void turnOff() {
            isOn = false;
            System.out.println(location + " light is OFF");
        }
        
        public boolean isOn() {
            return isOn;
        }
        
        public String getLocation() {
            return location;
        }
    }
    
    static class Thermostat {
        private int temperature = 20;
        
        public void setTemperature(int temp) {
            this.temperature = temp;
            System.out.println("Thermostat set to " + temp + "°C");
        }
        
        public void increaseTemperature() {
            temperature++;
            System.out.println("Temperature increased to " + temperature + "°C");
        }
        
        public void decreaseTemperature() {
            temperature--;
            System.out.println("Temperature decreased to " + temperature + "°C");
        }
        
        public int getTemperature() {
            return temperature;
        }
    }
    
    static class GarageDoor {
        private boolean isOpen = false;
        
        public void open() {
            isOpen = true;
            System.out.println("Garage door is OPENING");
        }
        
        public void close() {
            isOpen = false;
            System.out.println("Garage door is CLOSING");
        }
        
        public boolean isOpen() {
            return isOpen;
        }
    }
    
    // Concrete commands
    static class LightOnCommand implements CommandInterface {
        private Light light;
        
        public LightOnCommand(Light light) {
            this.light = light;
        }
        
        @Override
        public void execute() {
            light.turnOn();
        }
        
        @Override
        public void undo() {
            light.turnOff();
        }
        
        @Override
        public String getDescription() {
            return "Turn on " + light.getLocation() + " light";
        }
    }
    
    static class LightOffCommand implements CommandInterface {
        private Light light;
        
        public LightOffCommand(Light light) {
            this.light = light;
        }
        
        @Override
        public void execute() {
            light.turnOff();
        }
        
        @Override
        public void undo() {
            light.turnOn();
        }
        
        @Override
        public String getDescription() {
            return "Turn off " + light.getLocation() + " light";
        }
    }
    
    static class ThermostatUpCommand implements CommandInterface {
        private Thermostat thermostat;
        
        public ThermostatUpCommand(Thermostat thermostat) {
            this.thermostat = thermostat;
        }
        
        @Override
        public void execute() {
            thermostat.increaseTemperature();
        }
        
        @Override
        public void undo() {
            thermostat.decreaseTemperature();
        }
        
        @Override
        public String getDescription() {
            return "Increase thermostat temperature";
        }
    }
    
    static class ThermostatDownCommand implements CommandInterface {
        private Thermostat thermostat;
        
        public ThermostatDownCommand(Thermostat thermostat) {
            this.thermostat = thermostat;
        }
        
        @Override
        public void execute() {
            thermostat.decreaseTemperature();
        }
        
        @Override
        public void undo() {
            thermostat.increaseTemperature();
        }
        
        @Override
        public String getDescription() {
            return "Decrease thermostat temperature";
        }
    }
    
    static class GarageDoorOpenCommand implements CommandInterface {
        private GarageDoor garageDoor;
        
        public GarageDoorOpenCommand(GarageDoor garageDoor) {
            this.garageDoor = garageDoor;
        }
        
        @Override
        public void execute() {
            garageDoor.open();
        }
        
        @Override
        public void undo() {
            garageDoor.close();
        }
        
        @Override
        public String getDescription() {
            return "Open garage door";
        }
    }
    
    static class GarageDoorCloseCommand implements CommandInterface {
        private GarageDoor garageDoor;
        
        public GarageDoorCloseCommand(GarageDoor garageDoor) {
            this.garageDoor = garageDoor;
        }
        
        @Override
        public void execute() {
            garageDoor.close();
        }
        
        @Override
        public void undo() {
            garageDoor.open();
        }
        
        @Override
        public String getDescription() {
            return "Close garage door";
        }
    }
    
    // Macro command (composite command)
    static class MacroCommand implements CommandInterface {
        private CommandInterface[] commands;
        
        public MacroCommand(CommandInterface[] commands) {
            this.commands = commands;
        }
        
        @Override
        public void execute() {
            System.out.println("Executing macro command...");
            for (CommandInterface command : commands) {
                command.execute();
            }
        }
        
        @Override
        public void undo() {
            System.out.println("Undoing macro command...");
            for (int i = commands.length - 1; i >= 0; i--) {
                commands[i].undo();
            }
        }
        
        @Override
        public String getDescription() {
            return "Macro command with " + commands.length + " operations";
        }
    }
    
    // Invoker
    static class RemoteControl {
        private CommandInterface[] onCommands;
        private CommandInterface[] offCommands;
        private CommandInterface undoCommand;
        private Stack<CommandInterface> commandHistory = new Stack<>();
        
        public RemoteControl() {
            onCommands = new CommandInterface[7];
            offCommands = new CommandInterface[7];
        }
        
        public void setCommand(int slot, CommandInterface onCommand, CommandInterface offCommand) {
            onCommands[slot] = onCommand;
            offCommands[slot] = offCommand;
        }
        
        public void onButtonPressed(int slot) {
            if (onCommands[slot] != null) {
                onCommands[slot].execute();
                undoCommand = onCommands[slot];
                commandHistory.push(onCommands[slot]);
            }
        }
        
        public void offButtonPressed(int slot) {
            if (offCommands[slot] != null) {
                offCommands[slot].execute();
                undoCommand = offCommands[slot];
                commandHistory.push(offCommands[slot]);
            }
        }
        
        public void undoButtonPressed() {
            if (!commandHistory.isEmpty()) {
                CommandInterface lastCommand = commandHistory.pop();
                System.out.println("Undoing: " + lastCommand.getDescription());
                lastCommand.undo();
            } else {
                System.out.println("No commands to undo");
            }
        }
        
        public void executeCommand(CommandInterface command) {
            command.execute();
            commandHistory.push(command);
        }
    }
    
    // Smart home demonstration
    static class SmartHome {
        public static void demonstrateCommand() {
            System.out.println("🏠 SMART HOME - COMMAND PATTERN");
            System.out.println("==============================");
            
            // Create devices
            Light livingRoomLight = new Light("Living Room");
            Light kitchenLight = new Light("Kitchen");
            Thermostat thermostat = new Thermostat();
            GarageDoor garageDoor = new GarageDoor();
            
            // Create commands
            LightOnCommand livingRoomLightOn = new LightOnCommand(livingRoomLight);
            LightOffCommand livingRoomLightOff = new LightOffCommand(livingRoomLight);
            LightOnCommand kitchenLightOn = new LightOnCommand(kitchenLight);
            LightOffCommand kitchenLightOff = new LightOffCommand(kitchenLight);
            
            ThermostatUpCommand thermostatUp = new ThermostatUpCommand(thermostat);
            ThermostatDownCommand thermostatDown = new ThermostatDownCommand(thermostat);
            
            GarageDoorOpenCommand garageOpen = new GarageDoorOpenCommand(garageDoor);
            GarageDoorCloseCommand garageClose = new GarageDoorCloseCommand(garageDoor);
            
            // Create remote control
            RemoteControl remote = new RemoteControl();
            
            // Set up remote slots
            remote.setCommand(0, livingRoomLightOn, livingRoomLightOff);
            remote.setCommand(1, kitchenLightOn, kitchenLightOff);
            remote.setCommand(2, thermostatUp, thermostatDown);
            remote.setCommand(3, garageOpen, garageClose);
            
            // Demonstrate basic commands
            System.out.println("🎯 BASIC COMMANDS");
            System.out.println("=================");
            remote.onButtonPressed(0);  // Turn on living room light
            remote.onButtonPressed(1);  // Turn on kitchen light
            remote.onButtonPressed(2);  // Increase temperature
            remote.onButtonPressed(3);  // Open garage
            
            System.out.println();
            
            // Demonstrate undo functionality
            System.out.println("[STATE] UNDO FUNCTIONALITY");
            System.out.println("=====================");
            remote.undoButtonPressed(); // Undo garage open
            remote.undoButtonPressed(); // Undo temperature increase
            remote.undoButtonPressed(); // Undo kitchen light
            remote.undoButtonPressed(); // Undo living room light
            
            System.out.println();
            
            // Demonstrate macro command
            System.out.println("[DEMO] MACRO COMMAND");
            System.out.println("================");
            CommandInterface[] eveningRoutine = {
                livingRoomLightOn,
                kitchenLightOn,
                thermostatUp,
                thermostatUp  // Increase by 2 degrees
            };
            
            MacroCommand eveningMacro = new MacroCommand(eveningRoutine);
            remote.executeCommand(eveningMacro);
            
            System.out.println();
            remote.undoButtonPressed(); // Undo macro command
            
            System.out.println();
            
            // Demonstrate command history
            System.out.println("📜 COMMAND HISTORY");
            System.out.println("==================");
            System.out.println("All commands have been executed and can be undone in reverse order");
        }
    }
    
    public static void main(String[] args) {
        SmartHome.demonstrateCommand();
    }
}
