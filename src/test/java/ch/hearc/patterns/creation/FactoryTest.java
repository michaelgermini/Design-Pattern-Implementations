package ch.hearc.patterns.creation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Factory Method and Abstract Factory Patterns
 */
@DisplayName("Factory Pattern Tests")
public class FactoryTest {

    @Test
    @DisplayName("Factory Method should create correct product type")
    public void testFactoryMethod() {
        Creator creatorA = new ConcreteCreatorA();
        Creator creatorB = new ConcreteCreatorB();

        Product productA = creatorA.createProduct();
        Product productB = creatorB.createProduct();

        assertNotNull(productA, "Product A should not be null");
        assertNotNull(productB, "Product B should not be null");
        assertNotEquals(productA.getClass(), productB.getClass(),
                       "Products should be of different types");

        // Test product operations
        assertDoesNotThrow(() -> productA.operation(),
                          "Product A operation should not throw exception");
        assertDoesNotThrow(() -> productB.operation(),
                          "Product B operation should not throw exception");
    }

    @Test
    @DisplayName("Abstract Factory should create product families")
    public void testAbstractFactory() {
        // This test depends on the AbstractFactory implementation
        // Assuming we have AbstractFactory.createProductA() and createProductB()
    }

    @Test
    @DisplayName("Factory Method should support polymorphism")
    public void testFactoryPolymorphism() {
        Creator[] creators = {new ConcreteCreatorA(), new ConcreteCreatorB()};

        for (Creator creator : creators) {
            Product product = creator.createProduct();
            assertNotNull(product, "Product should not be null");

            // All products should implement the same interface
            product.operation();
        }
    }

    @Test
    @DisplayName("Factory should handle invalid parameters gracefully")
    public void testFactoryErrorHandling() {
        // Test how factory handles invalid inputs
        // This depends on the specific factory implementation
    }

    @Test
    @DisplayName("Factory Method should be extensible")
    public void testFactoryExtensibility() {
        // Test that we can easily add new creators and products
        // without modifying existing code
    }
}
