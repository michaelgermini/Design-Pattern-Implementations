package ch.hearc.patterns.behavioral;

/**
 * Strategy Pattern - Defines a family of interchangeable algorithms
 * 
 * Motivation:
 * - Encapsulate different algorithms
 * - Allow algorithm interchangeability
 * - Avoid multiple conditions
 * 
 * Usage:
 * - Sorting algorithms
 * - Payment methods
 * - Compression strategies
 * - Search algorithms
 */

// Strategy interface
interface PaymentStrategy {
    void pay(int amount);
    String getStrategyName();
}

// Concrete strategies
class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    private String cvv;
    
    public CreditCardPayment(String cardNumber, String cvv) {
        this.cardNumber = cardNumber;
        this.cvv = cvv;
    }
    
    @Override
    public void pay(int amount) {
        System.out.println("Payment of " + amount + "€ by credit card");
        System.out.println("Card number: " + maskCardNumber(cardNumber));
    }
    
    @Override
    public String getStrategyName() {
        return "Credit card";
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() > 4) {
            return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
        }
        return cardNumber;
    }
}

class PayPalPayment implements PaymentStrategy {
    private String email;
    
    public PayPalPayment(String email) {
        this.email = email;
    }
    
    @Override
    public void pay(int amount) {
        System.out.println("Payment of " + amount + "€ via PayPal");
        System.out.println("Email: " + email);
    }
    
    @Override
    public String getStrategyName() {
        return "PayPal";
    }
}

class BankTransferPayment implements PaymentStrategy {
    private String accountNumber;
    
    public BankTransferPayment(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    @Override
    public void pay(int amount) {
        System.out.println("Payment of " + amount + "€ by bank transfer");
        System.out.println("Account: " + maskAccountNumber(accountNumber));
    }
    
    @Override
    public String getStrategyName() {
        return "Bank transfer";
    }
    
    private String maskAccountNumber(String accountNumber) {
        if (accountNumber.length() > 4) {
            return "****" + accountNumber.substring(accountNumber.length() - 4);
        }
        return accountNumber;
    }
}

// Context that uses the strategy
class ShoppingCart {
    private PaymentStrategy paymentStrategy;
    
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.paymentStrategy = strategy;
    }
    
    public void checkout(int totalAmount) {
        if (paymentStrategy == null) {
            System.out.println("Please select a payment method");
            return;
        }
        
        System.out.println("=== Order finalization ===");
        System.out.println("Payment method: " + paymentStrategy.getStrategyName());
        paymentStrategy.pay(totalAmount);
        System.out.println("Order finalized successfully!");
    }
}

/**
 * Main class demonstrating Strategy pattern usage
 */
public class Strategy {
    
    public static void main(String[] args) {
        // Creating the shopping cart
        ShoppingCart cart = new ShoppingCart();
        
        // Different payment strategies
        PaymentStrategy creditCard = new CreditCardPayment("1234-5678-9012-3456", "123");
        PaymentStrategy paypal = new PayPalPayment("client@example.com");
        PaymentStrategy bankTransfer = new BankTransferPayment("CH9300762011623852957");
        
        // Testing with different strategies
        System.out.println("=== Testing with credit card ===");
        cart.setPaymentStrategy(creditCard);
        cart.checkout(150);
        
        System.out.println("\n=== Testing with PayPal ===");
        cart.setPaymentStrategy(paypal);
        cart.checkout(75);
        
        System.out.println("\n=== Testing with bank transfer ===");
        cart.setPaymentStrategy(bankTransfer);
        cart.checkout(200);
        
        // Demonstrating interchangeability
        System.out.println("\n=== Demonstrating interchangeability ===");
        demonstrateInterchangeability();
    }
    
    /**
     * Demonstrates how strategies can be interchangeable
     */
    private static void demonstrateInterchangeability() {
        ShoppingCart cart = new ShoppingCart();
        int[] amounts = {50, 100, 25, 300};
        PaymentStrategy[] strategies = {
            new CreditCardPayment("1111-2222-3333-4444", "123"),
            new PayPalPayment("user@paypal.com"),
            new BankTransferPayment("CH1234567890123456789"),
            new CreditCardPayment("5555-6666-7777-8888", "456")
        };
        
        for (int i = 0; i < amounts.length; i++) {
            System.out.println("Transaction " + (i + 1) + ":");
            cart.setPaymentStrategy(strategies[i]);
            cart.checkout(amounts[i]);
            System.out.println();
        }
    }
}
