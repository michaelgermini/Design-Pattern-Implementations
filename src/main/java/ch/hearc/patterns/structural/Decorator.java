package ch.hearc.patterns.structural;

import java.util.ArrayList;
import java.util.List;

/**
 * Decorator Pattern
 * 
 * Attach additional responsibilities to an object dynamically.
 * Provides a flexible alternative to subclassing for extending functionality.
 * 
 * Use cases:
 * - I/O streams in Java
 * - GUI component styling
 * - Middleware systems
 * - Caching layers
 */
public class Decorator {
    
    // Component interface
    interface Coffee {
        double getCost();
        String getDescription();
    }
    
    // Concrete component
    static class SimpleCoffee implements Coffee {
        @Override
        public double getCost() {
            return 1.0;
        }
        
        @Override
        public String getDescription() {
            return "Simple coffee";
        }
    }
    
    // Decorator base class
    static abstract class CoffeeDecorator implements Coffee {
        protected Coffee coffee;
        
        public CoffeeDecorator(Coffee coffee) {
            this.coffee = coffee;
        }
        
        @Override
        public double getCost() {
            return coffee.getCost();
        }
        
        @Override
        public String getDescription() {
            return coffee.getDescription();
        }
    }
    
    // Concrete decorators
    static class MilkDecorator extends CoffeeDecorator {
        public MilkDecorator(Coffee coffee) {
            super(coffee);
        }
        
        @Override
        public double getCost() {
            return super.getCost() + 0.5;
        }
        
        @Override
        public String getDescription() {
            return super.getDescription() + ", milk";
        }
    }
    
    static class SugarDecorator extends CoffeeDecorator {
        public SugarDecorator(Coffee coffee) {
            super(coffee);
        }
        
        @Override
        public double getCost() {
            return super.getCost() + 0.2;
        }
        
        @Override
        public String getDescription() {
            return super.getDescription() + ", sugar";
        }
    }
    
    static class WhipDecorator extends CoffeeDecorator {
        public WhipDecorator(Coffee coffee) {
            super(coffee);
        }
        
        @Override
        public double getCost() {
            return super.getCost() + 0.7;
        }
        
        @Override
        public String getDescription() {
            return super.getDescription() + ", whipped cream";
        }
    }
    
    static class VanillaDecorator extends CoffeeDecorator {
        public VanillaDecorator(Coffee coffee) {
            super(coffee);
        }
        
        @Override
        public double getCost() {
            return super.getCost() + 0.3;
        }
        
        @Override
        public String getDescription() {
            return super.getDescription() + ", vanilla";
        }
    }
    
    // Coffee shop demonstration
    static class CoffeeShop {
        public static void demonstrateDecorator() {
            System.out.println("☕ COFFEE SHOP - DECORATOR PATTERN");
            System.out.println("==================================");
            
            // Simple coffee
            Coffee simpleCoffee = new SimpleCoffee();
            System.out.println("Order: " + simpleCoffee.getDescription());
            System.out.println("Cost: $" + simpleCoffee.getCost());
            System.out.println();
            
            // Coffee with milk
            Coffee coffeeWithMilk = new MilkDecorator(simpleCoffee);
            System.out.println("Order: " + coffeeWithMilk.getDescription());
            System.out.println("Cost: $" + coffeeWithMilk.getCost());
            System.out.println();
            
            // Coffee with milk and sugar
            Coffee coffeeWithMilkAndSugar = new SugarDecorator(coffeeWithMilk);
            System.out.println("Order: " + coffeeWithMilkAndSugar.getDescription());
            System.out.println("Cost: $" + coffeeWithMilkAndSugar.getCost());
            System.out.println();
            
            // Fancy coffee with everything
            Coffee fancyCoffee = new WhipDecorator(
                new VanillaDecorator(
                    new SugarDecorator(
                        new MilkDecorator(simpleCoffee)
                    )
                )
            );
            System.out.println("Order: " + fancyCoffee.getDescription());
            System.out.println("Cost: $" + fancyCoffee.getCost());
            System.out.println();
            
            // Demonstrate dynamic composition
            System.out.println("🎯 DYNAMIC COMPOSITION EXAMPLE");
            System.out.println("==============================");
            
            Coffee baseCoffee = new SimpleCoffee();
            List<String> additions = java.util.Arrays.asList("milk", "sugar", "vanilla", "whip");
            
            for (String addition : additions) {
                switch (addition) {
                    case "milk":
                        baseCoffee = new MilkDecorator(baseCoffee);
                        break;
                    case "sugar":
                        baseCoffee = new SugarDecorator(baseCoffee);
                        break;
                    case "vanilla":
                        baseCoffee = new VanillaDecorator(baseCoffee);
                        break;
                    case "whip":
                        baseCoffee = new WhipDecorator(baseCoffee);
                        break;
                }
                System.out.println("Added " + addition + ": " + baseCoffee.getDescription() + " - $" + baseCoffee.getCost());
            }
        }
    }
    
    public static void main(String[] args) {
        CoffeeShop.demonstrateDecorator();
    }
}
