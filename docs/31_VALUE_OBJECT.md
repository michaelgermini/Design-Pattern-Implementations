# Value Object Pattern

## Overview

The **Value Object Pattern** represents objects that are defined by their attributes rather than their identity. Value objects are immutable and their equality is based on their state, not their reference identity.

## Intent

- Represent immutable objects defined by their attributes
- Implement equality based on state rather than identity
- Provide thread-safe, side-effect-free operations
- Model concepts that don't have a conceptual identity
- Reduce bugs by eliminating mutable state

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Client    │───▶│  Value Object   │
│             │    │                 │
└─────────────┘    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │   Entity        │
                    │ (contains VO)   │
                    └─────────────────┘
```

## Participants

- **ValueObject**: Immutable object defined by its attributes
- **Entity**: Mutable object that may contain value objects
- **Client**: Uses value objects without worrying about identity

## Implementation

### Basic Value Object

```java
public final class Money implements Comparable<Money> {
    private final BigDecimal amount;
    private final Currency currency;
    
    // Private constructor to enforce factory method usage
    private Money(BigDecimal amount, Currency currency) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places");
        }
        
        this.amount = amount.setScale(2, RoundingMode.HALF_EVEN);
        this.currency = currency;
    }
    
    // Factory method
    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }
    
    public static Money of(double amount, Currency currency) {
        return new Money(BigDecimal.valueOf(amount), currency);
    }
    
    public static Money of(String amount, Currency currency) {
        return new Money(new BigDecimal(amount), currency);
    }
    
    // Zero value factory methods
    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }
    
    // Arithmetic operations return new instances
    public Money add(Money other) {
        checkCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }
    
    public Money subtract(Money other) {
        checkCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }
    
    public Money multiply(BigDecimal multiplier) {
        return new Money(amount.multiply(multiplier), currency);
    }
    
    public Money multiply(double multiplier) {
        return multiply(BigDecimal.valueOf(multiplier));
    }
    
    public Money divide(BigDecimal divisor) {
        return new Money(amount.divide(divisor, 2, RoundingMode.HALF_EVEN), currency);
    }
    
    public Money negate() {
        return new Money(amount.negate(), currency);
    }
    
    public boolean isPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public boolean isNegative() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }
    
    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }
    
    // Comparison
    @Override
    public int compareTo(Money other) {
        checkCurrency(other);
        return amount.compareTo(other.amount);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Money money = (Money) obj;
        return amount.equals(money.amount) && currency.equals(money.currency);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }
    
    @Override
    public String toString() {
        return amount + " " + currency.getCurrencyCode();
    }
    
    // Getters (no setters to maintain immutability)
    public BigDecimal getAmount() {
        return amount;
    }
    
    public Currency getCurrency() {
        return currency;
    }
    
    private void checkCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Cannot operate on money with different currencies: " + 
                currency + " vs " + other.currency);
        }
    }
}
```

### Address Value Object

```java
public final class Address {
    private final String street;
    private final String city;
    private final String state;
    private final String zipCode;
    private final String country;
    
    private Address(String street, String city, String state, String zipCode, String country) {
        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
    }
    
    public static Address of(String street, String city, String state, String zipCode, String country) {
        validateParameters(street, city, state, zipCode, country);
        return new Address(street, city, state, zipCode, country);
    }
    
    public static Address of(String street, String city, String state, String zipCode) {
        return of(street, city, state, zipCode, "USA");
    }
    
    private static void validateParameters(String street, String city, String state, 
                                         String zipCode, String country) {
        if (street == null || street.trim().isEmpty()) {
            throw new IllegalArgumentException("Street cannot be null or empty");
        }
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }
        if (state == null || state.trim().isEmpty()) {
            throw new IllegalArgumentException("State cannot be null or empty");
        }
        if (zipCode == null || zipCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Zip code cannot be null or empty");
        }
        if (country == null || country.trim().isEmpty()) {
            throw new IllegalArgumentException("Country cannot be null or empty");
        }
    }
    
    // Business methods
    public boolean isInState(String state) {
        return this.state.equalsIgnoreCase(state);
    }
    
    public boolean isInCountry(String country) {
        return this.country.equalsIgnoreCase(country);
    }
    
    public String getFullAddress() {
        return String.format("%s, %s, %s %s, %s", 
                           street, city, state, zipCode, country);
    }
    
    public Address withStreet(String newStreet) {
        return new Address(newStreet, city, state, zipCode, country);
    }
    
    public Address withCity(String newCity) {
        return new Address(street, newCity, state, zipCode, country);
    }
    
    public Address withZipCode(String newZipCode) {
        return new Address(street, city, state, newZipCode, country);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Address address = (Address) obj;
        return Objects.equals(street, address.street) &&
               Objects.equals(city, address.city) &&
               Objects.equals(state, address.state) &&
               Objects.equals(zipCode, address.zipCode) &&
               Objects.equals(country, address.country);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(street, city, state, zipCode, country);
    }
    
    @Override
    public String toString() {
        return getFullAddress();
    }
    
    // Getters
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZipCode() { return zipCode; }
    public String getCountry() { return country; }
}
```

### Email Value Object

```java
public final class Email implements Comparable<Email> {
    private final String address;
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    private Email(String address) {
        if (address == null) {
            throw new IllegalArgumentException("Email address cannot be null");
        }
        
        String trimmed = address.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + address);
        }
        
        this.address = trimmed;
    }
    
    public static Email of(String address) {
        return new Email(address);
    }
    
    public String getLocalPart() {
        int atIndex = address.indexOf('@');
        return address.substring(0, atIndex);
    }
    
    public String getDomainPart() {
        int atIndex = address.indexOf('@');
        return address.substring(atIndex + 1);
    }
    
    public String getTLD() {
        String domain = getDomainPart();
        int lastDot = domain.lastIndexOf('.');
        return lastDot > 0 ? domain.substring(lastDot + 1) : domain;
    }
    
    public boolean isFromDomain(String domain) {
        return getDomainPart().equalsIgnoreCase(domain);
    }
    
    public boolean isFromTopLevelDomain(String tld) {
        return getTLD().equalsIgnoreCase(tld);
    }
    
    public Email mask() {
        String localPart = getLocalPart();
        if (localPart.length() <= 2) {
            return Email.of(localPart.charAt(0) + "***@" + getDomainPart());
        }
        
        String maskedLocal = localPart.charAt(0) + 
                           "*".repeat(localPart.length() - 2) + 
                           localPart.charAt(localPart.length() - 1);
        
        return Email.of(maskedLocal + "@" + getDomainPart());
    }
    
    @Override
    public int compareTo(Email other) {
        return address.compareTo(other.address);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Email email = (Email) obj;
        return address.equals(email.address);
    }
    
    @Override
    public int hashCode() {
        return address.hashCode();
    }
    
    @Override
    public String toString() {
        return address;
    }
    
    public String getAddress() {
        return address;
    }
}
```

## Use Cases

### 1. Person Entity with Value Objects

```java
public class Person {
    private final Long id; // Entity identity
    private final String firstName;
    private final String lastName;
    private final Email email;
    private final Address address;
    private final LocalDate dateOfBirth;
    
    public Person(Long id, String firstName, String lastName, Email email, 
                 Address address, LocalDate dateOfBirth) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }
    
    public Person updateEmail(Email newEmail) {
        return new Person(id, firstName, lastName, newEmail, address, dateOfBirth);
    }
    
    public Person updateAddress(Address newAddress) {
        return new Person(id, firstName, lastName, email, newAddress, dateOfBirth);
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
    
    public boolean isAdult() {
        return getAge() >= 18;
    }
    
    // Getters
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Email getEmail() { return email; }
    public Address getAddress() { return address; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Person person = (Person) obj;
        return Objects.equals(id, person.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Person{" +
                "id=" + id +
                ", name='" + getFullName() + '\'' +
                ", email=" + email +
                '}';
    }
}
```

### 2. Product with Price Value Object

```java
public class Product {
    private final Long id;
    private final String name;
    private final String description;
    private final Money price;
    private final ProductCategory category;
    private int stockQuantity;
    
    public Product(Long id, String name, String description, Money price, 
                  ProductCategory category, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
    }
    
    public Product updatePrice(Money newPrice) {
        return new Product(id, name, description, newPrice, category, stockQuantity);
    }
    
    public Product updateStock(int newStockQuantity) {
        return new Product(id, name, description, price, category, newStockQuantity);
    }
    
    public Money getTotalValue() {
        return price.multiply(BigDecimal.valueOf(stockQuantity));
    }
    
    public boolean isInStock() {
        return stockQuantity > 0;
    }
    
    public boolean canFulfillOrder(int requestedQuantity) {
        return stockQuantity >= requestedQuantity;
    }
    
    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Money getPrice() { return price; }
    public ProductCategory getCategory() { return category; }
    public int getStockQuantity() { return stockQuantity; }
}

public final class ProductCategory {
    private final String name;
    private final String description;
    
    public ProductCategory(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        ProductCategory that = (ProductCategory) obj;
        return Objects.equals(name, that.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
    
    @Override
    public String toString() {
        return name;
    }
    
    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
}
```

### 3. Order with Money Calculations

```java
public class Order {
    private final Long id;
    private final Long customerId;
    private final List<OrderItem> items;
    private final Money subtotal;
    private final Money tax;
    private final Money shipping;
    private final Money total;
    private final LocalDateTime orderDate;
    
    public Order(Long id, Long customerId, List<OrderItem> items, 
                Money subtotal, Money tax, Money shipping, LocalDateTime orderDate) {
        this.id = id;
        this.customerId = customerId;
        this.items = List.copyOf(items); // Defensive copy
        this.subtotal = subtotal;
        this.tax = tax;
        this.shipping = shipping;
        this.total = subtotal.add(tax).add(shipping);
        this.orderDate = orderDate;
    }
    
    public static Order create(Long customerId, List<OrderItem> items, 
                              BigDecimal taxRate, Money shippingCost) {
        Money subtotal = calculateSubtotal(items);
        Money tax = subtotal.multiply(taxRate);
        Money total = subtotal.add(tax).add(shippingCost);
        
        return new Order(null, customerId, items, subtotal, tax, shippingCost, 
                        LocalDateTime.now());
    }
    
    private static Money calculateSubtotal(List<OrderItem> items) {
        return items.stream()
                   .map(OrderItem::getTotalPrice)
                   .reduce(Money.zero(Currency.getInstance("USD")), Money::add);
    }
    
    public int getTotalItemCount() {
        return items.stream().mapToInt(OrderItem::getQuantity).sum();
    }
    
    public boolean isExpensiveOrder() {
        return total.compareTo(Money.of(1000, total.getCurrency())) > 0;
    }
    
    // Getters
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public List<OrderItem> getItems() { return items; }
    public Money getSubtotal() { return subtotal; }
    public Money getTax() { return tax; }
    public Money getShipping() { return shipping; }
    public Money getTotal() { return total; }
    public LocalDateTime getOrderDate() { return orderDate; }
}

public final class OrderItem {
    private final Long productId;
    private final String productName;
    private final int quantity;
    private final Money unitPrice;
    private final Money totalPrice;
    
    public OrderItem(Long productId, String productName, int quantity, Money unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    // Getters
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public Money getUnitPrice() { return unitPrice; }
    public Money getTotalPrice() { return totalPrice; }
}
```

## Advanced Features

### 1. Value Object with Validation

```java
public abstract class ValidatedValueObject {
    protected void validate() {
        // Template method for validation
        doValidate();
    }
    
    protected abstract void doValidate();
}

public final class PhoneNumber extends ValidatedValueObject {
    private final String number;
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\+?\\d{1,4}?[-.\\s]?\\(?\\d{1,3}\\)?[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}$");
    
    public PhoneNumber(String number) {
        this.number = normalize(number);
        validate();
    }
    
    private String normalize(String number) {
        if (number == null) {
            throw new IllegalArgumentException("Phone number cannot be null");
        }
        return number.replaceAll("[\\s\\-\\(\\)]", "");
    }
    
    @Override
    protected void doValidate() {
        if (number.isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty");
        }
        if (!PHONE_PATTERN.matcher(number).matches()) {
            throw new IllegalArgumentException("Invalid phone number format: " + number);
        }
    }
    
    public String getAreaCode() {
        if (number.startsWith("+")) {
            return number.substring(1, 4);
        }
        return number.substring(0, 3);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        PhoneNumber that = (PhoneNumber) obj;
        return number.equals(that.number);
    }
    
    @Override
    public int hashCode() {
        return number.hashCode();
    }
    
    @Override
    public String toString() {
        return number;
    }
    
    public String getNumber() {
        return number;
    }
}
```

### 2. Value Object Registry

```java
public class ValueObjectRegistry {
    private static final Map<String, Object> registry = new ConcurrentHashMap<>();
    
    @SuppressWarnings("unchecked")
    public static <T> T getOrCreate(String key, Supplier<T> factory) {
        return (T) registry.computeIfAbsent(key, k -> factory.get());
    }
    
    public static <T> void register(String key, T value) {
        registry.put(key, value);
    }
    
    public static void clear() {
        registry.clear();
    }
    
    public static int size() {
        return registry.size();
    }
}

// Usage with currencies
public final class CurrencyRegistry {
    private static final Map<String, Currency> currencies = new HashMap<>();
    
    static {
        currencies.put("USD", Currency.getInstance("USD"));
        currencies.put("EUR", Currency.getInstance("EUR"));
        currencies.put("GBP", Currency.getInstance("GBP"));
        currencies.put("JPY", Currency.getInstance("JPY"));
    }
    
    public static Currency getCurrency(String code) {
        Currency currency = currencies.get(code.toUpperCase());
        if (currency == null) {
            throw new IllegalArgumentException("Unknown currency: " + code);
        }
        return currency;
    }
    
    public static Set<String> getSupportedCurrencies() {
        return new HashSet<>(currencies.keySet());
    }
}
```

### 3. Value Object with Operations

```java
public abstract class ArithmeticValueObject<T extends ArithmeticValueObject<T>> 
        implements Comparable<T> {
    
    protected abstract T add(T other);
    protected abstract T subtract(T other);
    protected abstract T multiply(BigDecimal factor);
    protected abstract T divide(BigDecimal divisor);
    protected abstract boolean isZero();
    protected abstract boolean isPositive();
    protected abstract boolean isNegative();
    
    public T negate() {
        return multiply(BigDecimal.valueOf(-1));
    }
    
    public T abs() {
        return isNegative() ? negate() : (T) this;
    }
    
    public T max(T other) {
        return compareTo(other) >= 0 ? (T) this : other;
    }
    
    public T min(T other) {
        return compareTo(other) <= 0 ? (T) this : other;
    }
}

public final class Percentage extends ArithmeticValueObject<Percentage> {
    private final BigDecimal value;
    
    private Percentage(BigDecimal value) {
        this.value = value.setScale(4, RoundingMode.HALF_EVEN);
    }
    
    public static Percentage of(BigDecimal value) {
        return new Percentage(value);
    }
    
    public static Percentage of(double value) {
        return new Percentage(BigDecimal.valueOf(value));
    }
    
    public static Percentage of(String value) {
        return new Percentage(new BigDecimal(value));
    }
    
    public static Percentage zero() {
        return new Percentage(BigDecimal.ZERO);
    }
    
    public static Percentage hundred() {
        return new Percentage(BigDecimal.valueOf(100));
    }
    
    @Override
    protected Percentage add(Percentage other) {
        return new Percentage(value.add(other.value));
    }
    
    @Override
    protected Percentage subtract(Percentage other) {
        return new Percentage(value.subtract(other.value));
    }
    
    @Override
    protected Percentage multiply(BigDecimal factor) {
        return new Percentage(value.multiply(factor));
    }
    
    @Override
    protected Percentage divide(BigDecimal divisor) {
        return new Percentage(value.divide(divisor, 4, RoundingMode.HALF_EVEN));
    }
    
    @Override
    protected boolean isZero() {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }
    
    @Override
    protected boolean isPositive() {
        return value.compareTo(BigDecimal.ZERO) > 0;
    }
    
    @Override
    protected boolean isNegative() {
        return value.compareTo(BigDecimal.ZERO) < 0;
    }
    
    public Money applyTo(Money amount) {
        BigDecimal factor = value.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_EVEN);
        return amount.multiply(factor);
    }
    
    @Override
    public int compareTo(Percentage other) {
        return value.compareTo(other.value);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Percentage that = (Percentage) obj;
        return value.equals(that.value);
    }
    
    @Override
    public int hashCode() {
        return value.hashCode();
    }
    
    @Override
    public String toString() {
        return value + "%";
    }
    
    public BigDecimal getValue() {
        return value;
    }
}
```

## Benefits

1. **Immutability**: Thread-safe and side-effect-free
2. **Equality by Value**: Equality based on state, not identity
3. **Self-Documenting**: Clear intent and constraints
4. **Testability**: Easy to test and reason about
5. **Performance**: Can be cached and reused safely
6. **Conceptual Clarity**: Models domain concepts accurately

## Drawbacks

1. **Memory Usage**: Many instances for different values
2. **Creation Overhead**: Factory methods and validation
3. **Limited Operations**: Cannot modify existing instances
4. **Learning Curve**: Different from traditional mutable objects

## Related Patterns

- **Entity**: Mutable objects with identity
- **DTO**: Data transfer objects (often value objects)
- **Immutable Object**: Similar concept, broader scope
- **Flyweight**: Shares immutable objects

## Best Practices

1. **Make Them Immutable**: No setters, all fields final
2. **Override equals/hashCode**: Based on all significant fields
3. **Provide Factory Methods**: For validation and construction
4. **Validate in Constructor**: Ensure validity at creation time
5. **Document Constraints**: Clearly document value constraints

## Example: Financial System with Value Objects

```java
public class BankAccount {
    private final Long accountId;
    private final AccountNumber accountNumber;
    private Money balance;
    private final Currency currency;
    private final List<Transaction> transactions;
    
    public BankAccount(Long accountId, AccountNumber accountNumber, Currency currency) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.currency = currency;
        this.balance = Money.zero(currency);
        this.transactions = new ArrayList<>();
    }
    
    public void deposit(Money amount) {
        if (!amount.getCurrency().equals(currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        if (amount.isNegative()) {
            throw new IllegalArgumentException("Cannot deposit negative amount");
        }
        
        balance = balance.add(amount);
        Transaction transaction = new Transaction(
            TransactionType.DEPOSIT, amount, balance, LocalDateTime.now()
        );
        transactions.add(transaction);
    }
    
    public void withdraw(Money amount) {
        if (!amount.getCurrency().equals(currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        if (amount.isNegative()) {
            throw new IllegalArgumentException("Cannot withdraw negative amount");
        }
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds");
        }
        
        balance = balance.subtract(amount);
        Transaction transaction = new Transaction(
            TransactionType.WITHDRAWAL, amount.negate(), balance, LocalDateTime.now()
        );
        transactions.add(transaction);
    }
    
    public void transfer(BankAccount toAccount, Money amount) {
        withdraw(amount);
        toAccount.deposit(amount);
        
        // Log transfer transaction
        Transaction transferTransaction = new Transaction(
            TransactionType.TRANSFER, amount.negate(), balance, LocalDateTime.now()
        );
        transactions.add(transferTransaction);
    }
    
    // Getters
    public Long getAccountId() { return accountId; }
    public AccountNumber getAccountNumber() { return accountNumber; }
    public Money getBalance() { return balance; }
    public Currency getCurrency() { return currency; }
    public List<Transaction> getTransactions() { return List.copyOf(transactions); }
}

public final class AccountNumber {
    private final String number;
    private static final Pattern ACCOUNT_PATTERN = Pattern.compile("^\\d{10,12}$");
    
    public AccountNumber(String number) {
        String cleanNumber = number.replaceAll("[\\s-]", "");
        if (!ACCOUNT_PATTERN.matcher(cleanNumber).matches()) {
            throw new IllegalArgumentException("Invalid account number format");
        }
        this.number = cleanNumber;
    }
    
    public String getFormattedNumber() {
        // Format as XXXX-XXXX-XX
        return number.substring(0, 4) + "-" + 
               number.substring(4, 8) + "-" + 
               number.substring(8);
    }
    
    public String getBankCode() {
        return number.substring(0, 4);
    }
    
    public String getBranchCode() {
        return number.substring(4, 8);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        AccountNumber that = (AccountNumber) obj;
        return number.equals(that.number);
    }
    
    @Override
    public int hashCode() {
        return number.hashCode();
    }
    
    @Override
    public String toString() {
        return getFormattedNumber();
    }
    
    public String getNumber() {
        return number;
    }
}

public final class Transaction {
    private final TransactionId id;
    private final TransactionType type;
    private final Money amount;
    private final Money balanceAfter;
    private final LocalDateTime timestamp;
    
    public Transaction(TransactionType type, Money amount, Money balanceAfter, 
                      LocalDateTime timestamp) {
        this.id = TransactionId.generate();
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
    }
    
    // Getters
    public TransactionId getId() { return id; }
    public TransactionType getType() { return type; }
    public Money getAmount() { return amount; }
    public Money getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getTimestamp() { return timestamp; }
}

public final class TransactionId {
    private final String value;
    
    private TransactionId(String value) {
        this.value = value;
    }
    
    public static TransactionId generate() {
        return new TransactionId(UUID.randomUUID().toString());
    }
    
    public static TransactionId of(String value) {
        return new TransactionId(value);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        TransactionId that = (TransactionId) obj;
        return value.equals(that.value);
    }
    
    @Override
    public int hashCode() {
        return value.hashCode();
    }
    
    @Override
    public String toString() {
        return value;
    }
    
    public String getValue() {
        return value;
    }
}

public enum TransactionType {
    DEPOSIT, WITHDRAWAL, TRANSFER
}

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
```

## Conclusion

The Value Object Pattern is essential for modeling immutable concepts in domain-driven design. It provides thread-safe, side-effect-free objects that are defined by their state rather than identity. Value objects help create more robust, testable, and maintainable code by eliminating many common sources of bugs related to mutable state and object identity.
