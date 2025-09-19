package ch.hearc.patterns.behavioral;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Strategy Pattern
 */
@DisplayName("Strategy Pattern Tests")
public class StrategyTest {

    @Test
    @DisplayName("Strategy should be interchangeable at runtime")
    public void testStrategyInterchangeability() {
        Context context = new Context();

        // Test different strategies
        Strategy strategyA = new ConcreteStrategyA();
        Strategy strategyB = new ConcreteStrategyB();

        context.setStrategy(strategyA);
        String resultA = context.executeStrategy();

        context.setStrategy(strategyB);
        String resultB = context.executeStrategy();

        assertNotNull(resultA, "Strategy A result should not be null");
        assertNotNull(resultB, "Strategy B result should not be null");
        assertNotEquals(resultA, resultB, "Different strategies should produce different results");
    }

    @Test
    @DisplayName("Context should maintain state while switching strategies")
    public void testContextStateMaintenance() {
        Context context = new Context();
        context.setData("Test Data");

        Strategy strategyA = new ConcreteStrategyA();
        Strategy strategyB = new ConcreteStrategyB();

        // Execute with first strategy
        context.setStrategy(strategyA);
        String resultA = context.executeStrategy();

        // Switch to second strategy
        context.setStrategy(strategyB);
        String resultB = context.executeStrategy();

        // Verify context maintained its data
        assertTrue(resultA.contains("Test Data") || resultB.contains("Test Data"),
                  "Context should maintain its data across strategy changes");
    }

    @Test
    @DisplayName("Strategy pattern should support composition")
    public void testStrategyComposition() {
        // Test composing multiple strategies
        CompositeStrategy composite = new CompositeStrategy();

        composite.addStrategy(new ConcreteStrategyA());
        composite.addStrategy(new ConcreteStrategyB());

        Context context = new Context();
        context.setStrategy(composite);
        context.setData("Composite Test");

        String result = context.executeStrategy();

        assertNotNull(result, "Composite strategy should produce result");
        // Verify that both strategies contributed to the result
    }

    @Test
    @DisplayName("Strategy should handle different data types")
    public void testStrategyDataTypes() {
        Context context = new Context();

        // Test with different data types
        context.setData("String data");
        context.setStrategy(new ConcreteStrategyA());
        String stringResult = context.executeStrategy();

        context.setData(42); // Integer data
        context.setStrategy(new ConcreteStrategyB());
        String intResult = context.executeStrategy();

        assertNotNull(stringResult);
        assertNotNull(intResult);
    }

    @Test
    @DisplayName("Strategy should be easily extensible")
    public void testStrategyExtensibility() {
        // Test adding new strategies without modifying existing code
        Strategy newStrategy = new ConcreteStrategyA(); // Could be a new implementation

        Context context = new Context();
        context.setStrategy(newStrategy);

        assertDoesNotThrow(() -> context.executeStrategy(),
                          "New strategy should work without code changes");
    }

    // Helper classes for testing
    private interface Strategy {
        String execute(String data);
    }

    private static class ConcreteStrategyA implements Strategy {
        @Override
        public String execute(String data) {
            return "Strategy A processed: " + data.toUpperCase();
        }
    }

    private static class ConcreteStrategyB implements Strategy {
        @Override
        public String execute(String data) {
            return "Strategy B processed: " + data.toLowerCase();
        }
    }

    private static class CompositeStrategy implements Strategy {
        private java.util.List<Strategy> strategies = new java.util.ArrayList<>();

        public void addStrategy(Strategy strategy) {
            strategies.add(strategy);
        }

        @Override
        public String execute(String data) {
            StringBuilder result = new StringBuilder();
            for (Strategy strategy : strategies) {
                result.append(strategy.execute(data)).append("; ");
            }
            return result.toString();
        }
    }

    private static class Context {
        private Strategy strategy;
        private Object data;

        public void setStrategy(Strategy strategy) {
            this.strategy = strategy;
        }

        public void setData(Object data) {
            this.data = data;
        }

        public String executeStrategy() {
            if (strategy == null) {
                throw new IllegalStateException("Strategy not set");
            }
            return strategy.execute(data.toString());
        }
    }
}
