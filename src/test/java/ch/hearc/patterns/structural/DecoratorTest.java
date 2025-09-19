package ch.hearc.patterns.structural;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Decorator Pattern
 */
@DisplayName("Decorator Pattern Tests")
public class DecoratorTest {

    @Test
    @DisplayName("Decorator should add functionality to component")
    public void testDecoratorAddsFunctionality() {
        // Create a simple coffee
        Coffee simpleCoffee = new SimpleCoffee();

        // Decorate with milk
        Coffee coffeeWithMilk = new MilkDecorator(simpleCoffee);

        // Decorate with sugar
        Coffee fullyLoadedCoffee = new SugarDecorator(coffeeWithMilk);

        assertNotNull(simpleCoffee, "Simple coffee should not be null");
        assertNotNull(coffeeWithMilk, "Coffee with milk should not be null");
        assertNotNull(fullyLoadedCoffee, "Fully loaded coffee should not be null");

        // Test that decorators add cost
        assertTrue(fullyLoadedCoffee.getCost() > simpleCoffee.getCost(),
                  "Decorated coffee should cost more than simple coffee");

        // Test that decorators add description
        assertTrue(fullyLoadedCoffee.getDescription().length() >
                  simpleCoffee.getDescription().length(),
                  "Decorated coffee description should be longer");
    }

    @Test
    @DisplayName("Multiple decorators should stack correctly")
    public void testMultipleDecorators() {
        Coffee coffee = new SimpleCoffee();

        // Add multiple decorators
        coffee = new MilkDecorator(coffee);
        coffee = new SugarDecorator(coffee);
        coffee = new VanillaDecorator(coffee);
        coffee = new WhipDecorator(coffee);

        // Each decorator should add to cost and description
        double expectedMinCost = 2.0 + 0.5 + 0.3 + 0.4 + 0.5; // Base + all decorators
        assertTrue(coffee.getCost() >= expectedMinCost,
                  "Total cost should include all decorators");

        // Description should contain all decorator names
        String description = coffee.getDescription().toLowerCase();
        assertTrue(description.contains("milk"), "Description should contain milk");
        assertTrue(description.contains("sugar"), "Description should contain sugar");
        assertTrue(description.contains("vanilla"), "Description should contain vanilla");
        assertTrue(description.contains("whip"), "Description should contain whip");
    }

    @Test
    @DisplayName("Decorators should maintain component interface")
    public void testDecoratorMaintainsInterface() {
        Coffee component = new SimpleCoffee();
        Coffee decorated = new MilkDecorator(component);

        // Both should implement the same interface
        assertTrue(component instanceof Coffee);
        assertTrue(decorated instanceof Coffee);

        // Both should have the same methods available
        assertDoesNotThrow(() -> component.getCost());
        assertDoesNotThrow(() -> component.getDescription());
        assertDoesNotThrow(() -> decorated.getCost());
        assertDoesNotThrow(() -> decorated.getDescription());
    }

    @Test
    @DisplayName("Decorator should be transparent to client")
    public void testDecoratorTransparency() {
        Coffee coffee = new SimpleCoffee();

        // Client should be able to use decorated and undecorated objects identically
        double originalCost = coffee.getCost();
        String originalDescription = coffee.getDescription();

        // Add decorator
        coffee = new MilkDecorator(coffee);

        // Should still work the same way
        assertTrue(coffee.getCost() > originalCost);
        assertNotEquals(originalDescription, coffee.getDescription());
        assertTrue(coffee.getDescription().contains(originalDescription));
    }

    @Test
    @DisplayName("Decorators should be removable")
    public void testDecoratorRemovability() {
        Coffee coffee = new SimpleCoffee();
        double originalCost = coffee.getCost();

        // Add decorator
        Coffee decoratedCoffee = new MilkDecorator(coffee);

        // Should be able to work with both versions
        assertTrue(decoratedCoffee.getCost() > originalCost);
        assertEquals(originalCost, coffee.getCost());
    }

    @Test
    @DisplayName("Decorator pattern should support dynamic decoration")
    public void testDynamicDecoration() {
        Coffee coffee = new SimpleCoffee();

        // Start with simple coffee
        assertEquals("Simple Coffee", coffee.getDescription());

        // Dynamically add features based on conditions
        if (Math.random() > 0.5) {
            coffee = new MilkDecorator(coffee);
            assertTrue(coffee.getDescription().contains("Milk"));
        }

        if (Math.random() > 0.5) {
            coffee = new SugarDecorator(coffee);
            assertTrue(coffee.getDescription().contains("Sugar"));
        }

        // Final coffee should have some combination of features
        assertTrue(coffee.getDescription().startsWith("Simple Coffee"));
    }

    @Test
    @DisplayName("Decorator should handle edge cases")
    public void testDecoratorEdgeCases() {
        // Test with null component (should throw exception)
        assertThrows(NullPointerException.class, () -> {
            new MilkDecorator(null);
        });

        // Test multiple same decorators
        Coffee coffee = new SimpleCoffee();
        coffee = new MilkDecorator(coffee);
        coffee = new MilkDecorator(coffee); // Double milk

        assertTrue(coffee.getDescription().contains("Milk"));
        assertTrue(coffee.getCost() >= 2.5); // Base + 2 milk decorators
    }

    @Test
    @DisplayName("Decorator should support complex combinations")
    public void testComplexCombinations() {
        // Test complex decorator combinations
        Coffee coffee = new SimpleCoffee();

        // Create a complex coffee drink
        coffee = new MilkDecorator(coffee);
        coffee = new SugarDecorator(coffee);
        coffee = new VanillaDecorator(coffee);
        coffee = new WhipDecorator(coffee);

        String description = coffee.getDescription();
        double cost = coffee.getCost();

        // Verify all components are present
        assertTrue(description.contains("Simple Coffee"));
        assertTrue(description.contains("Milk"));
        assertTrue(description.contains("Sugar"));
        assertTrue(description.contains("Vanilla"));
        assertTrue(description.contains("Whip"));

        // Verify cost calculation
        assertTrue(cost > 2.0); // More than base cost
        assertTrue(cost < 10.0); // Reasonable upper limit
    }

    // Helper interface and classes for testing
    private interface Coffee {
        double getCost();
        String getDescription();
    }

    private static class SimpleCoffee implements Coffee {
        @Override
        public double getCost() {
            return 2.0;
        }

        @Override
        public String getDescription() {
            return "Simple Coffee";
        }
    }

    private static class CoffeeDecorator implements Coffee {
        protected Coffee decoratedCoffee;

        public CoffeeDecorator(Coffee coffee) {
            if (coffee == null) {
                throw new NullPointerException("Coffee cannot be null");
            }
            this.decoratedCoffee = coffee;
        }

        @Override
        public double getCost() {
            return decoratedCoffee.getCost();
        }

        @Override
        public String getDescription() {
            return decoratedCoffee.getDescription();
        }
    }

    private static class MilkDecorator extends CoffeeDecorator {
        public MilkDecorator(Coffee coffee) {
            super(coffee);
        }

        @Override
        public double getCost() {
            return super.getCost() + 0.5;
        }

        @Override
        public String getDescription() {
            return super.getDescription() + ", Milk";
        }
    }

    private static class SugarDecorator extends CoffeeDecorator {
        public SugarDecorator(Coffee coffee) {
            super(coffee);
        }

        @Override
        public double getCost() {
            return super.getCost() + 0.3;
        }

        @Override
        public String getDescription() {
            return super.getDescription() + ", Sugar";
        }
    }

    private static class VanillaDecorator extends CoffeeDecorator {
        public VanillaDecorator(Coffee coffee) {
            super(coffee);
        }

        @Override
        public double getCost() {
            return super.getCost() + 0.4;
        }

        @Override
        public String getDescription() {
            return super.getDescription() + ", Vanilla";
        }
    }

    private static class WhipDecorator extends CoffeeDecorator {
        public WhipDecorator(Coffee coffee) {
            super(coffee);
        }

        @Override
        public double getCost() {
            return super.getCost() + 0.5;
        }

        @Override
        public String getDescription() {
            return super.getDescription() + ", Whip";
        }
    }
}
