package ch.hearc.patterns.structural;

import java.util.HashMap;
import java.util.Map;

/**
 * Flyweight Pattern - Use sharing to support large numbers of fine-grained objects efficiently
 * 
 * Motivation:
 * - Reduce memory usage when dealing with large numbers of similar objects
 * - Share common state between objects
 * - Improve performance by reducing object creation overhead
 * 
 * Usage:
 * - Text editors (character rendering)
 * - Game development (tile systems)
 * - GUI frameworks (widget sharing)
 * - Database connection pooling
 */

// Intrinsic state (shared)
class CharacterStyle {
    private String font;
    private int size;
    private String color;
    
    public CharacterStyle(String font, int size, String color) {
        this.font = font;
        this.size = size;
        this.color = color;

}
    
    public void render(char character, int x, int y) {
        System.out.println("Rendering '" + character + "' at (" + x + "," + y + 
                          ") with font=" + font + ", size=" + size + ", color=" + color);

}
    
    @Override
    public String toString() {
        return "Style{font='" + font + "', size=" + size + ", color='" + color + "'

}";

}

}

// Flyweight Factory
class CharacterStyleFactory {
    private Map<String, CharacterStyle> styles = new HashMap<>();
    
    public CharacterStyle getStyle(String font, int size, String color) {
        String key = font + "_" + size + "_" + color;
        
        if (!styles.containsKey(key)) {
            styles.put(key, new CharacterStyle(font, size, color));
            System.out.println("Creating new style: " + key);

} else {
            System.out.println("Reusing existing style: " + key);

}
        
        return styles.get(key);

}
    
    public int getStyleCount() {
        return styles.size();

}

}

// Flyweight with extrinsic state
class Character {
    private char value;
    private CharacterStyle style;
    private int x, y; // Extrinsic state (position)
    
    public Character(char value, CharacterStyle style, int x, int y) {
        this.value = value;
        this.style = style;
        this.x = x;
        this.y = y;

}
    
    public void render() {
        style.render(value, x, y);

}
    
    @Override
    public String toString() {
        return "Character{value='" + value + "', style=" + style + ", pos=(" + x + "," + y + ")

}";

}

}

// Advanced Flyweight: Game Tile System
class TileType {
    private String texture;
    private boolean walkable;
    private int movementCost;
    
    public TileType(String texture, boolean walkable, int movementCost) {
        this.texture = texture;
        this.walkable = walkable;
        this.movementCost = movementCost;

}
    
    public void render(int x, int y) {
        System.out.println("Rendering tile at (" + x + "," + y + 
                          ") with texture='" + texture + "', walkable=" + walkable);

}
    
    public boolean isWalkable() {
        return walkable;

}
    
    public int getMovementCost() {
        return movementCost;

}

}

class TileFactory {
    private Map<String, TileType> tileTypes = new HashMap<>();
    
    public TileType getTileType(String texture, boolean walkable, int movementCost) {
        String key = texture + "_" + walkable + "_" + movementCost;
        
        if (!tileTypes.containsKey(key)) {
            tileTypes.put(key, new TileType(texture, walkable, movementCost));
            System.out.println("Creating new tile type: " + key);

}
        
        return tileTypes.get(key);

}
    
    public int getTileTypeCount() {
        return tileTypes.size();

}

}

class GameTile {
    private TileType type;
    private int x, y;
    
    public GameTile(TileType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;

}
    
    public void render() {
        type.render(x, y);

}
    
    public boolean isWalkable() {
        return type.isWalkable();

}
    
    public int getMovementCost() {
        return type.getMovementCost();

}

}

/**
 * Main class demonstrating Flyweight pattern usage
 */
public class Flyweight {
    
    public static void main(String[] args) {
        System.out.println("[FLYWEIGHT] FLYWEIGHT PATTERN DEMONSTRATION");
        System.out.println("==================================\n");
        
        // Character rendering example
        System.out.println("1. CHARACTER RENDERING SYSTEM:");
        CharacterStyleFactory styleFactory = new CharacterStyleFactory();
        
        // Create characters with shared styles
        Character[] characters = {
            new Character('H', styleFactory.getStyle("Arial", 12, "black"), 0, 0),
            new Character('e', styleFactory.getStyle("Arial", 12, "black"), 10, 0),
            new Character('l', styleFactory.getStyle("Arial", 12, "black"), 20, 0),
            new Character('l', styleFactory.getStyle("Arial", 12, "black"), 30, 0),
            new Character('o', styleFactory.getStyle("Arial", 12, "black"), 40, 0),
            new Character('!', styleFactory.getStyle("Arial", 12, "red"), 50, 0),
            new Character('W', styleFactory.getStyle("Times", 14, "blue"), 0, 20),
            new Character('o', styleFactory.getStyle("Times", 14, "blue"), 15, 20),
            new Character('r', styleFactory.getStyle("Times", 14, "blue"), 30, 20),
            new Character('l', styleFactory.getStyle("Times", 14, "blue"), 45, 20),
            new Character('d', styleFactory.getStyle("Times", 14, "blue"), 60, 20)

};
        
        System.out.println("\nRendering characters:");
        for (Character c : characters) {
            c.render();

}
        
        System.out.println("\nTotal styles created: " + styleFactory.getStyleCount());
        System.out.println("Characters created: " + characters.length);
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Game tile system example
        System.out.println("2. GAME TILE SYSTEM:");
        TileFactory tileFactory = new TileFactory();
        
        // Create a 5x5 game map
        GameTile[][] gameMap = new GameTile[5][5];
        
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (i == 0 || i == 4 || j == 0 || j == 4) {
                    // Border walls
                    gameMap[i][j] = new GameTile(
                        tileFactory.getTileType("stone", false, 0), i, j);

} else if (i == 2 && j == 2) {
                    // Center obstacle
                    gameMap[i][j] = new GameTile(
                        tileFactory.getTileType("rock", false, 0), i, j);

} else {
                    // Grass tiles
                    gameMap[i][j] = new GameTile(
                        tileFactory.getTileType("grass", true, 1), i, j);

}

}

}
        
        System.out.println("\nRendering game map:");
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                gameMap[i][j].render();

}

}
        
        System.out.println("\nTotal tile types created: " + tileFactory.getTileTypeCount());
        System.out.println("Total tiles in map: " + (5 * 5));
        
        System.out.println("\n" + createSeparator(50) + "\n");
        
        // Memory optimization demonstration
        System.out.println("3. MEMORY OPTIMIZATION DEMONSTRATION:");
        System.out.println("Without Flyweight (naive approach):");
        System.out.println("- Each character would have its own style object");
        System.out.println("- 11 characters × 1 style object each = 11 style objects");
        System.out.println("- Memory usage: High");
        
        System.out.println("\nWith Flyweight pattern:");
        System.out.println("- Shared style objects between similar characters");
        System.out.println("- 11 characters × shared styles = " + styleFactory.getStyleCount() + " style objects");
        System.out.println("- Memory usage: Optimized");
        
        System.out.println("\nMemory savings: " + (11 - styleFactory.getStyleCount()) + " style objects");
        
        System.out.println("\n[SUCCESS] Flyweight pattern demonstration completed!");
        System.out.println("\nKey benefits:");
        System.out.println("• Reduced memory usage for large numbers of similar objects");
        System.out.println("• Shared intrinsic state between objects");
        System.out.println("• Improved performance through object reuse");
        System.out.println("• Efficient handling of fine-grained objects");

}

}
