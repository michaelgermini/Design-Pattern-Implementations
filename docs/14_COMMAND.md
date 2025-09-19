# Command Pattern

## Overview

The **Command Pattern** encapsulates a request as an object, thereby letting you parameterize clients with different requests, queue operations, and support undo operations.

## Intent

- Encapsulate a request as an object
- Parameterize clients with different requests
- Queue operations
- Support undo operations
- Decouple sender from receiver

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│   Client    │───▶│   Command       │───▶│  Receiver   │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                    ┌─────────────────┐
                    │ ConcreteCommand │
                    └─────────────────┘
```

## Participants

- **Command**: Declares an interface for executing an operation
- **ConcreteCommand**: Implements execute() by invoking the corresponding operation(s) on Receiver
- **Client**: Creates a ConcreteCommand object and sets its receiver
- **Invoker**: Asks the command to carry out the request
- **Receiver**: Knows how to perform the operations associated with carrying out a request

## Implementation

### Command Interface

```java
public interface Command {
    void execute();
    void undo();
}
```

### Concrete Commands

```java
public class LightOnCommand implements Command {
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
}
```

### Receiver

```java
public class Light {
    public void turnOn() {
        System.out.println("Light is ON");
    }
    
    public void turnOff() {
        System.out.println("Light is OFF");
    }
}
```

### Invoker

```java
public class RemoteControl {
    private Command[] onCommands;
    private Command[] offCommands;
    private Command undoCommand;
    
    public RemoteControl() {
        onCommands = new Command[7];
        offCommands = new Command[7];
        
        Command noCommand = new NoCommand();
        for (int i = 0; i < 7; i++) {
            onCommands[i] = noCommand;
            offCommands[i] = noCommand;
        }
        undoCommand = noCommand;
    }
    
    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }
    
    public void onButtonWasPushed(int slot) {
        onCommands[slot].execute();
        undoCommand = onCommands[slot];
    }
    
    public void offButtonWasPushed(int slot) {
        offCommands[slot].execute();
        undoCommand = offCommands[slot];
    }
    
    public void undoButtonWasPushed() {
        undoCommand.undo();
    }
}
```

## Use Cases

### 1. GUI Buttons and Menu Items

```java
// Button with command
Button saveButton = new Button("Save");
saveButton.setCommand(new SaveCommand(document));

// Menu item with command
MenuItem copyItem = new MenuItem("Copy");
copyItem.setCommand(new CopyCommand(editor));
```

### 2. Macro Recording

```java
public class MacroCommand implements Command {
    private List<Command> commands = new ArrayList<>();
    
    public void add(Command command) {
        commands.add(command);
    }
    
    @Override
    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }
    
    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
```

### 3. Transaction Processing

```java
public class TransactionCommand implements Command {
    private List<Command> operations = new ArrayList<>();
    
    public void addOperation(Command operation) {
        operations.add(operation);
    }
    
    @Override
    public void execute() {
        try {
            for (Command operation : operations) {
                operation.execute();
            }
        } catch (Exception e) {
            undo();
            throw e;
        }
    }
    
    @Override
    public void undo() {
        for (int i = operations.size() - 1; i >= 0; i--) {
            operations.get(i).undo();
        }
    }
}
```

## Advanced Features

### 1. Command History

```java
public class CommandHistory {
    private Stack<Command> history = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();
    
    public void execute(Command command) {
        command.execute();
        history.push(command);
        redoStack.clear();
    }
    
    public void undo() {
        if (!history.isEmpty()) {
            Command command = history.pop();
            command.undo();
            redoStack.push(command);
        }
    }
    
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            history.push(command);
        }
    }
}
```

### 2. Command Queue

```java
public class CommandQueue {
    private Queue<Command> queue = new LinkedList<>();
    private boolean processing = false;
    
    public void addCommand(Command command) {
        queue.offer(command);
        if (!processing) {
            processQueue();
        }
    }
    
    private void processQueue() {
        processing = true;
        while (!queue.isEmpty()) {
            Command command = queue.poll();
            command.execute();
        }
        processing = false;
    }
}
```

### 3. Logging Commands

```java
public class LoggingCommand implements Command {
    private Command command;
    private Logger logger;
    
    public LoggingCommand(Command command, Logger logger) {
        this.command = command;
        this.logger = logger;
    }
    
    @Override
    public void execute() {
        logger.info("Executing command: " + command.getClass().getSimpleName());
        try {
            command.execute();
            logger.info("Command executed successfully");
        } catch (Exception e) {
            logger.error("Command execution failed", e);
            throw e;
        }
    }
    
    @Override
    public void undo() {
        logger.info("Undoing command: " + command.getClass().getSimpleName());
        command.undo();
    }
}
```

## Benefits

1. **Decoupling**: Separates the object that invokes the operation from the one that knows how to perform it
2. **Extensibility**: Easy to add new commands without changing existing code
3. **Composability**: Commands can be composed into more complex commands
4. **Undo Support**: Natural support for undo/redo operations
5. **Queue Support**: Commands can be queued and executed later
6. **Logging**: Easy to log and audit operations

## Drawbacks

1. **Complexity**: Can add complexity for simple operations
2. **Memory Usage**: Each command object consumes memory
3. **Overhead**: Additional indirection layer

## Related Patterns

- **Memento**: Can be used to store state for undo operations
- **Chain of Responsibility**: Can be used to handle command processing
- **Strategy**: Commands can use different strategies for execution
- **Template Method**: Can define command execution templates

## Best Practices

1. **Keep Commands Simple**: Each command should do one thing well
2. **Use Command Composition**: Combine simple commands into complex ones
3. **Implement Undo Carefully**: Ensure undo operations are safe and consistent
4. **Consider Command History**: Implement history management for better UX
5. **Use Command Queuing**: For operations that need to be processed asynchronously

## Example: Smart Home System

```java
// Commands
public class LightOnCommand implements Command {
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
}

public class ThermostatUpCommand implements Command {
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
}

// Macro command for "Good Morning" scenario
public class GoodMorningCommand implements Command {
    private List<Command> commands = new ArrayList<>();
    
    public GoodMorningCommand(Light light, Thermostat thermostat, CoffeeMaker coffeeMaker) {
        commands.add(new LightOnCommand(light));
        commands.add(new ThermostatUpCommand(thermostat));
        commands.add(new CoffeeMakerOnCommand(coffeeMaker));
    }
    
    @Override
    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }
    
    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
```

## Conclusion

The Command Pattern is essential for building flexible, extensible systems that support operations like undo/redo, queuing, and logging. It's particularly useful in GUI applications, automation systems, and any scenario where you need to decouple the request from its execution.
