# Flyweight Pattern

## Overview
The Flyweight pattern uses sharing to support large numbers of fine-grained objects efficiently. It reduces memory usage by sharing common parts of state between multiple objects instead of keeping all of the data in each object.

## Intent
- Use sharing to support large numbers of fine-grained objects efficiently
- Reduce memory usage by sharing common state
- Separate intrinsic state (shared) from extrinsic state (unique)
- Improve performance when dealing with many similar objects

## Object Creation Mechanism
The Flyweight pattern uses a **shared state management** mechanism:
- **Flyweight**: Defines the interface for flyweight objects
- **Concrete Flyweight**: Implements the flyweight interface and stores intrinsic state
- **Flyweight Factory**: Creates and manages flyweight objects
- **Client**: Uses flyweight objects and provides extrinsic state

## Structure

```java
// Flyweight interface
public interface Flyweight {
    void operation(String extrinsicState);
}

// Concrete flyweight
public class ConcreteFlyweight implements Flyweight {
    private String intrinsicState;
    
    public ConcreteFlyweight(String intrinsicState) {
        this.intrinsicState = intrinsicState;
    }
    
    @Override
    public void operation(String extrinsicState) {
        System.out.println("ConcreteFlyweight: intrinsic=" + intrinsicState + ", extrinsic=" + extrinsicState);
    }
}

// Flyweight factory
public class FlyweightFactory {
    private Map<String, Flyweight> flyweights = new HashMap<>();
    
    public Flyweight getFlyweight(String key) {
        Flyweight flyweight = flyweights.get(key);
        if (flyweight == null) {
            flyweight = new ConcreteFlyweight(key);
            flyweights.put(key, flyweight);
        }
        return flyweight;
    }
    
    public int getFlyweightCount() {
        return flyweights.size();
    }
}

// Client
public class Client {
    public static void main(String[] args) {
        FlyweightFactory factory = new FlyweightFactory();
        
        Flyweight flyweight1 = factory.getFlyweight("shared");
        Flyweight flyweight2 = factory.getFlyweight("shared");
        
        flyweight1.operation("state1");
        flyweight2.operation("state2");
        
        System.out.println("Flyweight count: " + factory.getFlyweightCount());
    }
}
```

## Implementation Examples

### Character Rendering System
```java
// Flyweight interface for characters
public interface Character {
    void display(int x, int y, String color);
}

// Concrete flyweight for character styles
public class CharacterStyle implements Character {
    private String font;
    private int size;
    private String style;
    
    public CharacterStyle(String font, int size, String style) {
        this.font = font;
        this.size = size;
        this.style = style;
    }
    
    @Override
    public void display(int x, int y, String color) {
        System.out.println("Character at (" + x + "," + y + ") with font=" + font + 
                          ", size=" + size + ", style=" + style + ", color=" + color);
    }
    
    public String getFont() { return font; }
    public int getSize() { return size; }
    public String getStyle() { return style; }
}

// Flyweight factory for character styles
public class CharacterStyleFactory {
    private Map<String, CharacterStyle> styles = new HashMap<>();
    
    public CharacterStyle getStyle(String font, int size, String style) {
        String key = font + "_" + size + "_" + style;
        CharacterStyle characterStyle = styles.get(key);
        
        if (characterStyle == null) {
            characterStyle = new CharacterStyle(font, size, style);
            styles.put(key, characterStyle);
            System.out.println("Creating new character style: " + key);
        } else {
            System.out.println("Reusing existing character style: " + key);
        }
        
        return characterStyle;
    }
    
    public int getStyleCount() {
        return styles.size();
    }
}

// Client that uses character styles
public class TextRenderer {
    private CharacterStyleFactory styleFactory;
    
    public TextRenderer() {
        this.styleFactory = new CharacterStyleFactory();
    }
    
    public void renderText(String text, String font, int size, String style, String color) {
        CharacterStyle characterStyle = styleFactory.getStyle(font, size, style);
        
        for (int i = 0; i < text.length(); i++) {
            characterStyle.display(i * 10, 0, color);
        }
    }
}
```

### Game Tile System
```java
// Flyweight interface for tiles
public interface Tile {
    void render(int x, int y, String terrain);
}

// Concrete flyweight for tile types
public class TileType implements Tile {
    private String texture;
    private boolean walkable;
    private int movementCost;
    
    public TileType(String texture, boolean walkable, int movementCost) {
        this.texture = texture;
        this.walkable = walkable;
        this.movementCost = movementCost;
    }
    
    @Override
    public void render(int x, int y, String terrain) {
        System.out.println("Rendering tile at (" + x + "," + y + ") with texture=" + texture + 
                          ", walkable=" + walkable + ", cost=" + movementCost + ", terrain=" + terrain);
    }
    
    public String getTexture() { return texture; }
    public boolean isWalkable() { return walkable; }
    public int getMovementCost() { return movementCost; }
}

// Flyweight factory for tile types
public class TileTypeFactory {
    private Map<String, TileType> tileTypes = new HashMap<>();
    
    public TileType getTileType(String texture, boolean walkable, int movementCost) {
        String key = texture + "_" + walkable + "_" + movementCost;
        TileType tileType = tileTypes.get(key);
        
        if (tileType == null) {
            tileType = new TileType(texture, walkable, movementCost);
            tileTypes.put(key, tileType);
            System.out.println("Creating new tile type: " + key);
        } else {
            System.out.println("Reusing existing tile type: " + key);
        }
        
        return tileType;
    }
    
    public int getTileTypeCount() {
        return tileTypes.size();
    }
}

// Game map that uses tile types
public class GameMap {
    private TileTypeFactory tileFactory;
    private TileType[][] tiles;
    private int width;
    private int height;
    
    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.tileFactory = new TileTypeFactory();
        this.tiles = new TileType[width][height];
    }
    
    public void setTile(int x, int y, String texture, boolean walkable, int movementCost) {
        tiles[x][y] = tileFactory.getTileType(texture, walkable, movementCost);
    }
    
    public void render() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y] != null) {
                    tiles[x][y].render(x, y, "default");
                }
            }
        }
    }
    
    public int getUniqueTileTypes() {
        return tileFactory.getTileTypeCount();
    }
}
```

## Usage Examples

### Character Rendering
```java
// Using the flyweight pattern for character rendering
TextRenderer renderer = new TextRenderer();

// Render text with different styles
renderer.renderText("Hello", "Arial", 12, "normal", "black");
renderer.renderText("World", "Arial", 12, "normal", "red");
renderer.renderText("Flyweight", "Times", 14, "bold", "blue");

// Check how many unique styles were created
System.out.println("Unique character styles created: " + renderer.getStyleCount());
```

### Game Map Usage
```java
// Using the flyweight pattern for game tiles
GameMap map = new GameMap(5, 5);

// Create a simple map with grass and water tiles
for (int x = 0; x < 5; x++) {
    for (int y = 0; y < 5; y++) {
        if (x < 3) {
            map.setTile(x, y, "grass", true, 1);
        } else {
            map.setTile(x, y, "water", false, 2);
        }
    }
}

// Render the map
map.render();

// Check how many unique tile types were created
System.out.println("Unique tile types created: " + map.getUniqueTileTypes());
```

## When to Use

### ✅ Use Flyweight When:
- You have a large number of similar objects
- You want to reduce memory usage
- You can separate intrinsic state from extrinsic state
- You want to improve performance with many objects
- You have objects that can share common state

### ❌ Don't Use Flyweight When:
- You have few objects or objects are very different
- You cannot separate intrinsic and extrinsic state
- You want to avoid the complexity of state management
- You need to maintain object identity

## Benefits
- **Memory Efficiency**: Reduces memory usage by sharing common state
- **Performance**: Improves performance with many similar objects
- **Scalability**: Scales well with large numbers of objects
- **Reusability**: Promotes reuse of common state
- **Maintainability**: Centralizes state management

## Drawbacks
- **Complexity**: Adds complexity to state management
- **Thread Safety**: Requires careful handling in multi-threaded environments
- **Debugging**: Can be difficult to debug shared state
- **Overhead**: May have overhead for small numbers of objects

## Best Practices

### 1. Separate Intrinsic and Extrinsic State
```java
// Good: Clear separation of state
public class GoodFlyweight {
    private String intrinsicState; // Shared state
    
    public void operation(String extrinsicState) {
        // Use both intrinsic and extrinsic state
        System.out.println("Intrinsic: " + intrinsicState + ", Extrinsic: " + extrinsicState);
    }
}

// Avoid: Mixing state types
public class BadFlyweight {
    private String mixedState; // Don't mix shared and unique state
    
    public void operation() {
        // Hard to separate what's shared vs unique
    }
}
```

### 2. Use Immutable Intrinsic State
```java
// Good: Immutable intrinsic state
public class ImmutableFlyweight {
    private final String intrinsicState; // Final makes it immutable
    
    public ImmutableFlyweight(String intrinsicState) {
        this.intrinsicState = intrinsicState;
    }
    
    public void operation(String extrinsicState) {
        // Safe to share because intrinsic state is immutable
    }
}

// Avoid: Mutable intrinsic state
public class MutableFlyweight {
    private String intrinsicState; // Mutable - can cause issues when shared
    
    public void setIntrinsicState(String state) {
        this.intrinsicState = state; // Can break sharing
    }
}
```

### 3. Implement Proper Factory Management
```java
public class RobustFlyweightFactory {
    private final Map<String, Flyweight> flyweights = new ConcurrentHashMap<>();
    
    public Flyweight getFlyweight(String key) {
        return flyweights.computeIfAbsent(key, k -> {
            System.out.println("Creating new flyweight: " + k);
            return new ConcreteFlyweight(k);
        });
    }
    
    public void clear() {
        flyweights.clear();
    }
    
    public int size() {
        return flyweights.size();
    }
}
```

## Testing Considerations

### Testing Flyweight Pattern
```java
@Test
public void testFlyweightSharing() {
    FlyweightFactory factory = new FlyweightFactory();
    
    Flyweight flyweight1 = factory.getFlyweight("shared");
    Flyweight flyweight2 = factory.getFlyweight("shared");
    
    // Should be the same object
    assertSame(flyweight1, flyweight2);
    assertEquals(1, factory.getFlyweightCount());
}

@Test
public void testFlyweightOperation() {
    FlyweightFactory factory = new FlyweightFactory();
    Flyweight flyweight = factory.getFlyweight("test");
    
    // Test that operation works correctly
    assertDoesNotThrow(() -> flyweight.operation("extrinsic"));
}

@Test
public void testCharacterStyleSharing() {
    CharacterStyleFactory factory = new CharacterStyleFactory();
    
    CharacterStyle style1 = factory.getStyle("Arial", 12, "normal");
    CharacterStyle style2 = factory.getStyle("Arial", 12, "normal");
    
    // Should be the same object
    assertSame(style1, style2);
    assertEquals(1, factory.getStyleCount());
}
```

## Related Patterns
- **Singleton**: Flyweight factory is often implemented as singleton
- **Factory Method**: Used to create flyweight objects
- **Composite**: Can use flyweight for leaf nodes
- **State**: Similar to flyweight but focuses on object state

## Real-World Examples
- **Text Editors**: Character style sharing
- **Game Development**: Tile and sprite sharing
- **GUI Frameworks**: Widget style sharing
- **Document Processing**: Font and style sharing
- **Graphics Systems**: Texture and material sharing

## Performance Considerations
- **Memory Usage**: Significant reduction for many similar objects
- **Object Creation**: Reduced object creation overhead
- **Cache Performance**: Better cache utilization
- **Garbage Collection**: Reduced GC pressure

## Anti-Patterns to Avoid

### 1. Over-Sharing
```java
// Don't share everything
public class OverSharedFlyweight {
    private String everything; // Don't share unique state
    
    public void operation(String extrinsicState) {
        // This breaks the pattern
    }
}
```

### 2. Mutable Shared State
```java
// Don't make shared state mutable
public class MutableFlyweight {
    private String sharedState; // Mutable shared state
    
    public void setSharedState(String state) {
        this.sharedState = state; // Can break sharing
    }
}
```

### 3. Complex State Management
```java
// Don't make state management overly complex
public class ComplexFlyweight {
    private Map<String, Object> complexState; // Too complex
    
    public void operation(String extrinsicState) {
        // Complex state management
    }
}
```

## Advanced Patterns

### Flyweight with Object Pool
```java
public class FlyweightPool {
    private final Queue<Flyweight> pool = new LinkedList<>();
    private final FlyweightFactory factory;
    private final int maxSize;
    
    public FlyweightPool(FlyweightFactory factory, int maxSize) {
        this.factory = factory;
        this.maxSize = maxSize;
    }
    
    public Flyweight acquire(String key) {
        if (!pool.isEmpty()) {
            return pool.poll();
        }
        return factory.getFlyweight(key);
    }
    
    public void release(Flyweight flyweight) {
        if (pool.size() < maxSize) {
            pool.offer(flyweight);
        }
    }
}
```

### Flyweight with Weak References
```java
public class WeakFlyweightFactory {
    private final Map<String, WeakReference<Flyweight>> flyweights = new HashMap<>();
    
    public Flyweight getFlyweight(String key) {
        WeakReference<Flyweight> ref = flyweights.get(key);
        Flyweight flyweight = ref != null ? ref.get() : null;
        
        if (flyweight == null) {
            flyweight = new ConcreteFlyweight(key);
            flyweights.put(key, new WeakReference<>(flyweight));
        }
        
        return flyweight;
    }
    
    public void cleanup() {
        flyweights.entrySet().removeIf(entry -> entry.getValue().get() == null);
    }
}
```

## Summary
The Flyweight pattern is essential for managing large numbers of similar objects efficiently. It reduces memory usage by sharing common state and improves performance when dealing with many objects. The pattern is particularly useful in scenarios where you have many objects that can share common characteristics.
