package ch.hearc.patterns.structural;

/**
 * Bridge Pattern - Separates abstraction from implementation
 *
 * Motivation:
 * - Decouple an abstraction from its implementation
 * - Allow both to vary independently
 * - Avoid permanent binding between abstraction and implementation
 *
 * Usage:
 * - GUI frameworks
 * - Database drivers
 * - Platform-independent code
 * - Plugin architectures
 */

// Implementation interface
interface DrawingAPI {
    void drawCircle(int x, int y, int radius);
    void drawRectangle(int x, int y, int width, int height);
    String getAPI();
}

// Concrete implementations
class DrawingAPI1 implements DrawingAPI {
    @Override
    public void drawCircle(int x, int y, int radius) {
        System.out.println("API1: Drawing circle at (" + x + "," + y + ") with radius " + radius);
    }
    
    @Override
    public void drawRectangle(int x, int y, int width, int height) {
        System.out.println("API1: Drawing rectangle at (" + x + "," + y + ") with size " + width + "x" + height);
    }
    
    @Override
    public String getAPI() {
        return "Drawing API 1";
    }
}

class DrawingAPI2 implements DrawingAPI {
    @Override
    public void drawCircle(int x, int y, int radius) {
        System.out.println("API2: Circle at (" + x + "," + y + ") radius=" + radius);
    }
    
    @Override
    public void drawRectangle(int x, int y, int width, int height) {
        System.out.println("API2: Rectangle at (" + x + "," + y + ") size=" + width + "x" + height);
    }
    
    @Override
    public String getAPI() {
        return "Drawing API 2";
    }
}

// Abstraction
abstract class Shape {
    protected DrawingAPI drawingAPI;
    
    protected Shape(DrawingAPI drawingAPI) {
        this.drawingAPI = drawingAPI;
    }
    
    public abstract void draw();
    public abstract void resizeByPercentage(double percentage);
}

// Refined abstraction
class CircleShape extends Shape {
    private int x, y, radius;
    
    public CircleShape(int x, int y, int radius, DrawingAPI drawingAPI) {
        super(drawingAPI);
        this.x = x;
        this.y = y;
        this.radius = radius;
    }
    
    @Override
    public void draw() {
        drawingAPI.drawCircle(x, y, radius);
    }
    
    @Override
    public void resizeByPercentage(double percentage) {
        radius = (int) (radius * percentage);
        System.out.println("Circle resized by " + percentage + "% to radius " + radius);
    }
}

class RectangleShape extends Shape {
    private int x, y, width, height;
    
    public RectangleShape(int x, int y, int width, int height, DrawingAPI drawingAPI) {
        super(drawingAPI);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    
    @Override
    public void draw() {
        drawingAPI.drawRectangle(x, y, width, height);
    }
    
    @Override
    public void resizeByPercentage(double percentage) {
        width = (int) (width * percentage);
        height = (int) (height * percentage);
        System.out.println("Rectangle resized by " + percentage + "% to size " + width + "x" + height);
    }
}

/**
 * Main class demonstrating Bridge pattern usage
 */
class BridgeDemo {
    public static void main(String[] args) {
        System.out.println("[DECORATOR] BRIDGE PATTERN DEMONSTRATION");
        System.out.println("==============================\n");
        
        // Create different drawing APIs
        DrawingAPI api1 = new DrawingAPI1();
        DrawingAPI api2 = new DrawingAPI2();
        
        // Create shapes with different APIs
        Shape circle1 = new CircleShape(1, 2, 3, api1);
        Shape circle2 = new CircleShape(5, 7, 11, api2);
        Shape rectangle1 = new RectangleShape(2, 3, 4, 5, api1);
        Shape rectangle2 = new RectangleShape(6, 8, 10, 12, api2);
        
        // Draw all shapes
        System.out.println("Drawing shapes with different APIs:");
        circle1.draw();
        circle2.draw();
        rectangle1.draw();
        rectangle2.draw();
        
        System.out.println("\nResizing shapes:");
        circle1.resizeByPercentage(1.5);
        rectangle2.resizeByPercentage(0.8);
        
        System.out.println("\nRedrawing resized shapes:");
        circle1.draw();
        rectangle2.draw();
        
        System.out.println("\n[SUCCESS] Bridge pattern demonstration completed!");
        System.out.println("Key benefits:");
        System.out.println("- Abstraction and implementation can vary independently");
        System.out.println("- New drawing APIs can be added without changing shapes");
        System.out.println("- New shapes can be added without changing drawing APIs");
    }
}
