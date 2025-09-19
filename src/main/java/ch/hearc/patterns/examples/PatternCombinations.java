package ch.hearc.patterns.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Pattern Combinations - Demonstrating how patterns work together
 * 
 * This class shows practical examples of combining multiple design patterns
 * to solve complex real-world problems.
 */
public class PatternCombinations {
    
    // ===== COMBINATION 1: FACTORY + STRATEGY + OBSERVER =====
    
    /**
     * E-commerce system combining Factory, Strategy, and Observer patterns
     */
    public static class ECommerceSystem {
        
        // Strategy Pattern: Different payment methods
        interface PaymentStrategy {
            void processPayment(double amount);
            String getMethodName();
        }
        
        class CreditCardPayment implements PaymentStrategy {
            private String cardNumber;
            
            public CreditCardPayment(String cardNumber) {
                this.cardNumber = cardNumber;
            }
            
            @Override
            public void processPayment(double amount) {
                System.out.println("Processing credit card payment: $" + amount);
            }
            
            @Override
            public String getMethodName() {
                return "Credit Card";
            }
        }
        
        class PayPalPayment implements PaymentStrategy {
            private String email;
            
            public PayPalPayment(String email) {
                this.email = email;
            }
            
            @Override
            public void processPayment(double amount) {
                System.out.println("Processing PayPal payment: $" + amount);
            }
            
            @Override
            public String getMethodName() {
                return "PayPal";
            }
        }
        
        // Observer Pattern: Order status notifications
        interface OrderObserver {
            void update(String orderId, String status);
        }
        
        class CustomerNotification implements OrderObserver {
            private String customerEmail;
            
            public CustomerNotification(String customerEmail) {
                this.customerEmail = customerEmail;
            }
            
            @Override
            public void update(String orderId, String status) {
                System.out.println("Email to " + customerEmail + ": Order " + orderId + " status: " + status);
            }
        }
        
        class InventoryManager implements OrderObserver {
            @Override
            public void update(String orderId, String status) {
                if ("CONFIRMED".equals(status)) {
                    System.out.println("Inventory: Updating stock for order " + orderId);
                }
            }
        }
        
        // Factory Pattern: Creating different order types
        interface OrderFactory {
            Order createOrder(String customerId, double amount);
        }
        
        class StandardOrderFactory implements OrderFactory {
            @Override
            public Order createOrder(String customerId, double amount) {
                return new StandardOrder(customerId, amount);
            }
        }
        
        class PremiumOrderFactory implements OrderFactory {
            @Override
            public Order createOrder(String customerId, double amount) {
                return new PremiumOrder(customerId, amount);
            }
        }
        
        // Order classes
        abstract class Order {
            protected String orderId;
            protected String customerId;
            protected double amount;
            protected List<OrderObserver> observers = new ArrayList<>();
            protected PaymentStrategy paymentStrategy;
            
            public Order(String customerId, double amount) {
                this.orderId = "ORD-" + System.currentTimeMillis();
                this.customerId = customerId;
                this.amount = amount;
            }
            
            public void addObserver(OrderObserver observer) {
                observers.add(observer);
            }
            
            public void setPaymentStrategy(PaymentStrategy strategy) {
                this.paymentStrategy = strategy;
            }
            
            protected void notifyObservers(String status) {
                for (OrderObserver observer : observers) {
                    observer.update(orderId, status);
                }
            }
            
            public abstract void process();
        }
        
        class StandardOrder extends Order {
            public StandardOrder(String customerId, double amount) {
                super(customerId, amount);
            }
            
            @Override
            public void process() {
                System.out.println("Processing standard order: " + orderId);
                notifyObservers("PROCESSING");
                
                if (paymentStrategy != null) {
                    paymentStrategy.processPayment(amount);
                    notifyObservers("PAID");
                }
                
                notifyObservers("CONFIRMED");
            }
        }
        
        class PremiumOrder extends Order {
            public PremiumOrder(String customerId, double amount) {
                super(customerId, amount);
            }
            
            @Override
            public void process() {
                System.out.println("Processing premium order: " + orderId);
                notifyObservers("PROCESSING");
                
                if (paymentStrategy != null) {
                    paymentStrategy.processPayment(amount);
                    notifyObservers("PAID");
                }
                
                // Premium orders get priority processing
                System.out.println("Priority processing for premium order");
                notifyObservers("CONFIRMED");
            }
        }
    }
    
    // ===== COMBINATION 2: SINGLETON + FACTORY + DECORATOR =====
    
    /**
     * Logging system combining Singleton, Factory, and Decorator patterns
     */
    public static class LoggingSystem {
        
        // Singleton: Global logging configuration
        public static class LoggingConfig {
            private static volatile LoggingConfig instance;
            private String logLevel = "INFO";
            private String outputFormat = "TEXT";
            
            private LoggingConfig() {}
            
            public static LoggingConfig getInstance() {
                if (instance == null) {
                    synchronized (LoggingConfig.class) {
                        if (instance == null) {
                            instance = new LoggingConfig();
                        }
                    }
                }
                return instance;
            }
            
            public String getLogLevel() { return logLevel; }
            public void setLogLevel(String logLevel) { this.logLevel = logLevel; }
            public String getOutputFormat() { return outputFormat; }
            public void setOutputFormat(String outputFormat) { this.outputFormat = outputFormat; }
        }
        
        // Factory: Creating different logger types
        interface LoggerFactory {
            Logger createLogger(String name);
        }
        
        class ConsoleLoggerFactory implements LoggerFactory {
            @Override
            public Logger createLogger(String name) {
                return new ConsoleLogger(name);
            }
        }
        
        class FileLoggerFactory implements LoggerFactory {
            private String filePath;
            
            public FileLoggerFactory(String filePath) {
                this.filePath = filePath;
            }
            
            @Override
            public Logger createLogger(String name) {
                return new FileLogger(name, filePath);
            }
        }
        
        // Decorator: Adding functionality to loggers
        interface Logger {
            void log(String level, String message);
        }
        
        class ConsoleLogger implements Logger {
            private String name;
            
            public ConsoleLogger(String name) {
                this.name = name;
            }
            
            @Override
            public void log(String level, String message) {
                System.out.println("[" + level + "] " + name + ": " + message);
            }
        }
        
        class FileLogger implements Logger {
            private String name;
            private String filePath;
            
            public FileLogger(String name, String filePath) {
                this.name = name;
                this.filePath = filePath;
            }
            
            @Override
            public void log(String level, String message) {
                System.out.println("FILE[" + filePath + "] [" + level + "] " + name + ": " + message);
            }
        }
        
        abstract class LoggerDecorator implements Logger {
            protected Logger logger;
            
            public LoggerDecorator(Logger logger) {
                this.logger = logger;
            }
            
            @Override
            public void log(String level, String message) {
                logger.log(level, message);
            }
        }
        
        class TimestampDecorator extends LoggerDecorator {
            public TimestampDecorator(Logger logger) {
                super(logger);
            }
            
            @Override
            public void log(String level, String message) {
                String timestampedMessage = "[" + System.currentTimeMillis() + "] " + message;
                logger.log(level, timestampedMessage);
            }
        }
        
        class LevelFilterDecorator extends LoggerDecorator {
            private String minLevel;
            
            public LevelFilterDecorator(Logger logger, String minLevel) {
                super(logger);
                this.minLevel = minLevel;
            }
            
            @Override
            public void log(String level, String message) {
                if (shouldLog(level)) {
                    logger.log(level, message);
                }
            }
            
            private boolean shouldLog(String level) {
                String[] levels = {"DEBUG", "INFO", "WARN", "ERROR"};
                int messageLevel = getLevelIndex(level);
                int minLevelIndex = getLevelIndex(minLevel);
                return messageLevel >= minLevelIndex;
            }
            
            private int getLevelIndex(String level) {
                String[] levels = {"DEBUG", "INFO", "WARN", "ERROR"};
                for (int i = 0; i < levels.length; i++) {
                    if (levels[i].equals(level)) {
                        return i;
                    }
                }
                return 0;
            }
        }
    }
    
    /**
     * Main method demonstrating pattern combinations
     */
    public static void main(String[] args) {
        System.out.println("[CHAIN] PATTERN COMBINATIONS DEMONSTRATION");
        System.out.println("====================================\n");
        
        // Demo 1: E-commerce system
        System.out.println("🛒 E-COMMERCE SYSTEM (Factory + Strategy + Observer)");
        System.out.println("===================================================");
        
        ECommerceSystem ecommerce = new ECommerceSystem();
        
        // Create factories
        ECommerceSystem.OrderFactory standardFactory = ecommerce.new StandardOrderFactory();
        ECommerceSystem.OrderFactory premiumFactory = ecommerce.new PremiumOrderFactory();
        
        // Create payment strategies
        ECommerceSystem.PaymentStrategy creditCard = ecommerce.new CreditCardPayment("1234-5678-9012-3456");
        ECommerceSystem.PaymentStrategy paypal = ecommerce.new PayPalPayment("customer@example.com");
        
        // Create observers
        ECommerceSystem.OrderObserver customerNotif = ecommerce.new CustomerNotification("customer@example.com");
        ECommerceSystem.OrderObserver inventoryMgr = ecommerce.new InventoryManager();
        
        // Create and process orders
        ECommerceSystem.Order order1 = standardFactory.createOrder("CUST001", 150.0);
        order1.addObserver(customerNotif);
        order1.addObserver(inventoryMgr);
        order1.setPaymentStrategy(creditCard);
        order1.process();
        
        System.out.println();
        
        ECommerceSystem.Order order2 = premiumFactory.createOrder("CUST002", 500.0);
        order2.addObserver(customerNotif);
        order2.addObserver(inventoryMgr);
        order2.setPaymentStrategy(paypal);
        order2.process();
        
        System.out.println("\n" + createSeparator(60) + "\n");
        
        // Demo 2: Logging system
        System.out.println("📝 LOGGING SYSTEM (Singleton + Factory + Decorator)");
        System.out.println("==================================================");
        
        LoggingSystem logging = new LoggingSystem();
        
        // Configure global settings (Singleton)
        LoggingSystem.LoggingConfig config = LoggingSystem.LoggingConfig.getInstance();
        config.setLogLevel("INFO");
        config.setOutputFormat("TEXT");
        
        // Create logger factories
        LoggingSystem.LoggerFactory consoleFactory = logging.new ConsoleLoggerFactory();
        LoggingSystem.LoggerFactory fileFactory = logging.new FileLoggerFactory("/var/log/app.log");
        
        // Create base loggers
        LoggingSystem.Logger consoleLogger = consoleFactory.createLogger("AppLogger");
        LoggingSystem.Logger fileLogger = fileFactory.createLogger("FileLogger");
        
        // Decorate loggers with additional functionality
        LoggingSystem.Logger timestampedConsole = logging.new TimestampDecorator(consoleLogger);
        LoggingSystem.Logger filteredFile = logging.new LevelFilterDecorator(fileLogger, "WARN");
        LoggingSystem.Logger timestampedFilteredFile = logging.new TimestampDecorator(filteredFile);
        
        // Test logging
        consoleLogger.log("DEBUG", "This debug message won't show in filtered logger");
        consoleLogger.log("INFO", "This is an info message");
        consoleLogger.log("WARN", "This is a warning message");
        consoleLogger.log("ERROR", "This is an error message");
        
        System.out.println("\n--- Decorated Loggers ---");
        timestampedConsole.log("INFO", "Timestamped message");
        timestampedFilteredFile.log("DEBUG", "This won't show");
        timestampedFilteredFile.log("WARN", "This warning will show with timestamp");
        
        System.out.println("\n[SUCCESS] Pattern combinations demonstration completed!");
        System.out.println("\nKey insights:");
        System.out.println("• Patterns work together to solve complex problems");
        System.out.println("• Each pattern addresses a specific concern");
        System.out.println("• Combinations provide flexible, maintainable solutions");
        System.out.println("• Real-world systems often use multiple patterns");
    }
}
