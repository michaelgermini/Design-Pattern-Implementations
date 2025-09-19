# Memento Pattern

## Overview

The **Memento Pattern** captures and externalizes an object's internal state so that the object can be restored to this state later, without violating encapsulation.

## Intent

- Capture and externalize an object's internal state
- Restore an object to a previous state
- Maintain encapsulation of the object's internal state
- Support undo/redo operations
- Provide a way to save and restore object state

## Structure

```
┌─────────────┐    ┌─────────────────┐    ┌─────────────┐
│  Originator │───▶│    Memento      │◀───│   Caretaker │
│             │    │                 │    │             │
└─────────────┘    └─────────────────┘    └─────────────┘
                           │
                           │
                    ┌─────────────────┐
                    │ ConcreteMemento │
                    └─────────────────┘
```

## Participants

- **Originator**: Creates a memento containing a snapshot of its current internal state and uses the memento to restore its internal state
- **Memento**: Stores the internal state of the Originator
- **Caretaker**: Is responsible for the memento's safekeeping and never operates on or examines the contents of a memento

## Implementation

### Memento Interface

```java
public interface Memento {
    String getState();
    long getTimestamp();
}
```

### Originator

```java
public class TextEditor {
    private String content;
    private int cursorPosition;
    
    public TextEditor() {
        this.content = "";
        this.cursorPosition = 0;
    }
    
    public void write(String text) {
        content += text;
        cursorPosition += text.length();
        System.out.println("Content: " + content);
    }
    
    public void delete(int length) {
        if (cursorPosition >= length) {
            content = content.substring(0, cursorPosition - length);
            cursorPosition -= length;
            System.out.println("Content: " + content);
        }
    }
    
    public Memento createMemento() {
        return new TextMemento(content, cursorPosition);
    }
    
    public void restoreFromMemento(Memento memento) {
        if (memento instanceof TextMemento) {
            TextMemento textMemento = (TextMemento) memento;
            this.content = textMemento.getContent();
            this.cursorPosition = textMemento.getCursorPosition();
            System.out.println("Restored content: " + content);
        }
    }
    
    public String getContent() {
        return content;
    }
    
    public int getCursorPosition() {
        return cursorPosition;
    }
}
```

### Concrete Memento

```java
public class TextMemento implements Memento {
    private final String content;
    private final int cursorPosition;
    private final long timestamp;
    
    public TextMemento(String content, int cursorPosition) {
        this.content = content;
        this.cursorPosition = cursorPosition;
        this.timestamp = System.currentTimeMillis();
    }
    
    public String getContent() {
        return content;
    }
    
    public int getCursorPosition() {
        return cursorPosition;
    }
    
    @Override
    public String getState() {
        return "Content: " + content + ", Position: " + cursorPosition;
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
}
```

### Caretaker

```java
public class EditorHistory {
    private Stack<Memento> history;
    private Stack<Memento> redoStack;
    
    public EditorHistory() {
        this.history = new Stack<>();
        this.redoStack = new Stack<>();
    }
    
    public void save(Memento memento) {
        history.push(memento);
        redoStack.clear(); // Clear redo stack when new action is performed
    }
    
    public Memento undo() {
        if (!history.isEmpty()) {
            Memento memento = history.pop();
            redoStack.push(memento);
            return history.isEmpty() ? null : history.peek();
        }
        return null;
    }
    
    public Memento redo() {
        if (!redoStack.isEmpty()) {
            Memento memento = redoStack.pop();
            history.push(memento);
            return memento;
        }
        return null;
    }
    
    public boolean canUndo() {
        return history.size() > 1; // Need at least 2 states to undo
    }
    
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    public void clear() {
        history.clear();
        redoStack.clear();
    }
}
```

## Use Cases

### 1. Game Save System

```java
public class GameState {
    private int playerHealth;
    private int playerLevel;
    private int playerScore;
    private String currentLocation;
    private List<String> inventory;
    
    public GameState() {
        this.playerHealth = 100;
        this.playerLevel = 1;
        this.playerScore = 0;
        this.currentLocation = "Starting Area";
        this.inventory = new ArrayList<>();
    }
    
    public void takeDamage(int damage) {
        playerHealth = Math.max(0, playerHealth - damage);
        System.out.println("Player health: " + playerHealth);
    }
    
    public void gainExperience(int exp) {
        playerScore += exp;
        if (playerScore >= playerLevel * 100) {
            playerLevel++;
            System.out.println("Level up! Level: " + playerLevel);
        }
    }
    
    public void moveTo(String location) {
        currentLocation = location;
        System.out.println("Moved to: " + location);
    }
    
    public void addItem(String item) {
        inventory.add(item);
        System.out.println("Added item: " + item);
    }
    
    public GameMemento createMemento() {
        return new GameMemento(playerHealth, playerLevel, playerScore, 
                              currentLocation, new ArrayList<>(inventory));
    }
    
    public void restoreFromMemento(GameMemento memento) {
        this.playerHealth = memento.getPlayerHealth();
        this.playerLevel = memento.getPlayerLevel();
        this.playerScore = memento.getPlayerScore();
        this.currentLocation = memento.getCurrentLocation();
        this.inventory = new ArrayList<>(memento.getInventory());
        System.out.println("Game state restored");
    }
    
    // Getters
    public int getPlayerHealth() { return playerHealth; }
    public int getPlayerLevel() { return playerLevel; }
    public int getPlayerScore() { return playerScore; }
    public String getCurrentLocation() { return currentLocation; }
    public List<String> getInventory() { return inventory; }
}

public class GameMemento implements Memento {
    private final int playerHealth;
    private final int playerLevel;
    private final int playerScore;
    private final String currentLocation;
    private final List<String> inventory;
    private final long timestamp;
    
    public GameMemento(int playerHealth, int playerLevel, int playerScore, 
                      String currentLocation, List<String> inventory) {
        this.playerHealth = playerHealth;
        this.playerLevel = playerLevel;
        this.playerScore = playerScore;
        this.currentLocation = currentLocation;
        this.inventory = inventory;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters
    public int getPlayerHealth() { return playerHealth; }
    public int getPlayerLevel() { return playerLevel; }
    public int getPlayerScore() { return playerScore; }
    public String getCurrentLocation() { return currentLocation; }
    public List<String> getInventory() { return inventory; }
    
    @Override
    public String getState() {
        return String.format("Health: %d, Level: %d, Score: %d, Location: %s", 
                           playerHealth, playerLevel, playerScore, currentLocation);
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
}
```

### 2. Configuration Management

```java
public class ApplicationConfig {
    private Map<String, String> settings;
    private String theme;
    private int fontSize;
    private boolean autoSave;
    
    public ApplicationConfig() {
        this.settings = new HashMap<>();
        this.theme = "default";
        this.fontSize = 12;
        this.autoSave = true;
    }
    
    public void setSetting(String key, String value) {
        settings.put(key, value);
        System.out.println("Setting updated: " + key + " = " + value);
    }
    
    public void setTheme(String theme) {
        this.theme = theme;
        System.out.println("Theme changed to: " + theme);
    }
    
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
        System.out.println("Font size changed to: " + fontSize);
    }
    
    public void setAutoSave(boolean autoSave) {
        this.autoSave = autoSave;
        System.out.println("Auto-save: " + autoSave);
    }
    
    public ConfigMemento createMemento() {
        return new ConfigMemento(new HashMap<>(settings), theme, fontSize, autoSave);
    }
    
    public void restoreFromMemento(ConfigMemento memento) {
        this.settings = new HashMap<>(memento.getSettings());
        this.theme = memento.getTheme();
        this.fontSize = memento.getFontSize();
        this.autoSave = memento.isAutoSave();
        System.out.println("Configuration restored");
    }
    
    // Getters
    public Map<String, String> getSettings() { return settings; }
    public String getTheme() { return theme; }
    public int getFontSize() { return fontSize; }
    public boolean isAutoSave() { return autoSave; }
}

public class ConfigMemento implements Memento {
    private final Map<String, String> settings;
    private final String theme;
    private final int fontSize;
    private final boolean autoSave;
    private final long timestamp;
    
    public ConfigMemento(Map<String, String> settings, String theme, 
                        int fontSize, boolean autoSave) {
        this.settings = settings;
        this.theme = theme;
        this.fontSize = fontSize;
        this.autoSave = autoSave;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters
    public Map<String, String> getSettings() { return settings; }
    public String getTheme() { return theme; }
    public int getFontSize() { return fontSize; }
    public boolean isAutoSave() { return autoSave; }
    
    @Override
    public String getState() {
        return String.format("Theme: %s, FontSize: %d, AutoSave: %s", 
                           theme, fontSize, autoSave);
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
}
```

### 3. Database Transaction Management

```java
public class DatabaseTransaction {
    private List<String> operations;
    private Map<String, Object> data;
    
    public DatabaseTransaction() {
        this.operations = new ArrayList<>();
        this.data = new HashMap<>();
    }
    
    public void insert(String table, String key, Object value) {
        operations.add("INSERT " + table + " " + key + " " + value);
        data.put(key, value);
        System.out.println("Inserted: " + key + " = " + value);
    }
    
    public void update(String table, String key, Object value) {
        operations.add("UPDATE " + table + " " + key + " " + value);
        data.put(key, value);
        System.out.println("Updated: " + key + " = " + value);
    }
    
    public void delete(String table, String key) {
        operations.add("DELETE " + table + " " + key);
        data.remove(key);
        System.out.println("Deleted: " + key);
    }
    
    public TransactionMemento createMemento() {
        return new TransactionMemento(new ArrayList<>(operations), 
                                    new HashMap<>(data));
    }
    
    public void restoreFromMemento(TransactionMemento memento) {
        this.operations = new ArrayList<>(memento.getOperations());
        this.data = new HashMap<>(memento.getData());
        System.out.println("Transaction restored");
    }
    
    public void commit() {
        System.out.println("Transaction committed with " + operations.size() + " operations");
        operations.clear();
    }
    
    public void rollback() {
        System.out.println("Transaction rolled back");
        operations.clear();
        data.clear();
    }
    
    // Getters
    public List<String> getOperations() { return operations; }
    public Map<String, Object> getData() { return data; }
}
```

## Advanced Features

### 1. Selective State Saving

```java
public class SelectiveMemento implements Memento {
    private final Map<String, Object> state;
    private final long timestamp;
    
    public SelectiveMemento(Map<String, Object> state) {
        this.state = state;
        this.timestamp = System.currentTimeMillis();
    }
    
    public Object getState(String key) {
        return state.get(key);
    }
    
    public boolean hasState(String key) {
        return state.containsKey(key);
    }
    
    @Override
    public String getState() {
        return state.toString();
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
}

public class SelectiveOriginator {
    private String name;
    private int age;
    private String email;
    private String password; // Sensitive data
    
    public SelectiveOriginator(String name, int age, String email, String password) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.password = password;
    }
    
    public SelectiveMemento createMemento(boolean includeSensitive) {
        Map<String, Object> state = new HashMap<>();
        state.put("name", name);
        state.put("age", age);
        state.put("email", email);
        
        if (includeSensitive) {
            state.put("password", password);
        }
        
        return new SelectiveMemento(state);
    }
    
    public void restoreFromMemento(SelectiveMemento memento) {
        if (memento.hasState("name")) {
            name = (String) memento.getState("name");
        }
        if (memento.hasState("age")) {
            age = (Integer) memento.getState("age");
        }
        if (memento.hasState("email")) {
            email = (String) memento.getState("email");
        }
        if (memento.hasState("password")) {
            password = (String) memento.getState("password");
        }
    }
}
```

### 2. Memento with Metadata

```java
public class MetadataMemento implements Memento {
    private final String state;
    private final long timestamp;
    private final String description;
    private final String author;
    private final Map<String, Object> metadata;
    
    public MetadataMemento(String state, String description, String author) {
        this.state = state;
        this.timestamp = System.currentTimeMillis();
        this.description = description;
        this.author = author;
        this.metadata = new HashMap<>();
    }
    
    public void addMetadata(String key, Object value) {
        metadata.put(key, value);
    }
    
    public Object getMetadata(String key) {
        return metadata.get(key);
    }
    
    @Override
    public String getState() {
        return state;
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
}
```

### 3. Memento with Compression

```java
public class CompressedMemento implements Memento {
    private final byte[] compressedState;
    private final long timestamp;
    
    public CompressedMemento(String state) {
        this.compressedState = compress(state);
        this.timestamp = System.currentTimeMillis();
    }
    
    private byte[] compress(String data) {
        // Simple compression - in real implementation, use proper compression
        return data.getBytes();
    }
    
    private String decompress(byte[] data) {
        // Simple decompression
        return new String(data);
    }
    
    @Override
    public String getState() {
        return decompress(compressedState);
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
    
    public byte[] getCompressedState() {
        return compressedState;
    }
}
```

## Benefits

1. **Encapsulation**: Maintains encapsulation of object state
2. **Undo/Redo Support**: Natural support for undo/redo operations
3. **State History**: Easy to maintain state history
4. **Flexibility**: Can save and restore different parts of state
5. **Separation of Concerns**: Separates state management from business logic
6. **Reusability**: Memento can be reused across different contexts

## Drawbacks

1. **Memory Usage**: Can consume significant memory with many mementos
2. **Performance**: Creating and restoring mementos can be expensive
3. **Complexity**: Can add complexity for simple state management
4. **State Synchronization**: Need to ensure state consistency

## Related Patterns

- **Command**: Can be combined for undo/redo functionality
- **State**: Can store state transitions in mementos
- **Prototype**: Alternative approach to object copying
- **Observer**: Can notify observers of state changes

## Best Practices

1. **Selective State Saving**: Only save necessary state to reduce memory usage
2. **Memento Lifecycle**: Implement proper cleanup of old mementos
3. **State Validation**: Validate state before restoration
4. **Compression**: Consider compression for large state objects
5. **Metadata**: Add metadata to mementos for better management

## Example: Document Editor with Undo/Redo

```java
public class DocumentEditor {
    private String content;
    private int selectionStart;
    private int selectionEnd;
    private String font;
    private int fontSize;
    
    public DocumentEditor() {
        this.content = "";
        this.selectionStart = 0;
        this.selectionEnd = 0;
        this.font = "Arial";
        this.fontSize = 12;
    }
    
    public void insertText(String text) {
        content = content.substring(0, selectionStart) + text + 
                 content.substring(selectionEnd);
        selectionStart += text.length();
        selectionEnd = selectionStart;
        System.out.println("Inserted text: " + text);
    }
    
    public void deleteSelection() {
        content = content.substring(0, selectionStart) + 
                 content.substring(selectionEnd);
        selectionEnd = selectionStart;
        System.out.println("Deleted selection");
    }
    
    public void setSelection(int start, int end) {
        this.selectionStart = Math.max(0, Math.min(start, content.length()));
        this.selectionEnd = Math.max(selectionStart, Math.min(end, content.length()));
    }
    
    public void setFont(String font) {
        this.font = font;
        System.out.println("Font changed to: " + font);
    }
    
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
        System.out.println("Font size changed to: " + fontSize);
    }
    
    public DocumentMemento createMemento() {
        return new DocumentMemento(content, selectionStart, selectionEnd, 
                                 font, fontSize);
    }
    
    public void restoreFromMemento(DocumentMemento memento) {
        this.content = memento.getContent();
        this.selectionStart = memento.getSelectionStart();
        this.selectionEnd = memento.getSelectionEnd();
        this.font = memento.getFont();
        this.fontSize = memento.getFontSize();
        System.out.println("Document restored");
    }
    
    public String getContent() {
        return content;
    }
    
    public void display() {
        System.out.println("Content: " + content);
        System.out.println("Selection: " + selectionStart + "-" + selectionEnd);
        System.out.println("Font: " + font + ", Size: " + fontSize);
    }
}

public class DocumentMemento implements Memento {
    private final String content;
    private final int selectionStart;
    private final int selectionEnd;
    private final String font;
    private final int fontSize;
    private final long timestamp;
    
    public DocumentMemento(String content, int selectionStart, int selectionEnd, 
                          String font, int fontSize) {
        this.content = content;
        this.selectionStart = selectionStart;
        this.selectionEnd = selectionEnd;
        this.font = font;
        this.fontSize = fontSize;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters
    public String getContent() { return content; }
    public int getSelectionStart() { return selectionStart; }
    public int getSelectionEnd() { return selectionEnd; }
    public String getFont() { return font; }
    public int getFontSize() { return fontSize; }
    
    @Override
    public String getState() {
        return String.format("Content length: %d, Selection: %d-%d, Font: %s %d", 
                           content.length(), selectionStart, selectionEnd, font, fontSize);
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
}
```

## Conclusion

The Memento Pattern is essential for implementing undo/redo functionality and state management in applications. It's particularly useful in text editors, games, configuration management systems, and any scenario where you need to save and restore object state while maintaining encapsulation.
