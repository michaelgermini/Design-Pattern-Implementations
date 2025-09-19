# Specification Pattern

## Overview

The **Specification Pattern** allows you to define business rules as separate objects that can be combined and reused. It provides a way to encapsulate complex business logic in a composable and testable manner.

## Intent

- Separate business rules from business objects
- Make business rules composable and reusable
- Enable complex query construction
- Provide a clear, declarative way to express business rules
- Support validation and selection logic

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Client    │───▶│ Specification   │
│             │    │                 │
└─────────────┘    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │ CompositeSpec   │
                    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │ ConcreteSpec    │
                    └─────────────────┘
```

## Participants

- **Specification**: Defines the interface for specifications
- **CompositeSpecification**: Combines multiple specifications
- **ConcreteSpecification**: Implements specific business rules

## Implementation

### Specification Interface

```java
public interface Specification<T> {
    boolean isSatisfiedBy(T candidate);
    Specification<T> and(Specification<T> other);
    Specification<T> or(Specification<T> other);
    Specification<T> not();
}
```

### Abstract Base Specification

```java
public abstract class AbstractSpecification<T> implements Specification<T> {
    
    @Override
    public Specification<T> and(Specification<T> other) {
        return new AndSpecification<>(this, other);
    }
    
    @Override
    public Specification<T> or(Specification<T> other) {
        return new OrSpecification<>(this, other);
    }
    
    @Override
    public Specification<T> not() {
        return new NotSpecification<>(this);
    }
}
```

### Composite Specifications

```java
public class AndSpecification<T> extends AbstractSpecification<T> {
    private Specification<T> left;
    private Specification<T> right;
    
    public AndSpecification(Specification<T> left, Specification<T> right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public boolean isSatisfiedBy(T candidate) {
        return left.isSatisfiedBy(candidate) && right.isSatisfiedBy(candidate);
    }
}

public class OrSpecification<T> extends AbstractSpecification<T> {
    private Specification<T> left;
    private Specification<T> right;
    
    public OrSpecification(Specification<T> left, Specification<T> right) {
        this.left = left;
        this.right = right;
    }
    
    @Override
    public boolean isSatisfiedBy(T candidate) {
        return left.isSatisfiedBy(candidate) || right.isSatisfiedBy(candidate);
    }
}

public class NotSpecification<T> extends AbstractSpecification<T> {
    private Specification<T> specification;
    
    public NotSpecification(Specification<T> specification) {
        this.specification = specification;
    }
    
    @Override
    public boolean isSatisfiedBy(T candidate) {
        return !specification.isSatisfiedBy(candidate);
    }
}
```

### Concrete Specifications

```java
public class AgeSpecification extends AbstractSpecification<Person> {
    private int minAge;
    private int maxAge;
    
    public AgeSpecification(int minAge, int maxAge) {
        this.minAge = minAge;
        this.maxAge = maxAge;
    }
    
    @Override
    public boolean isSatisfiedBy(Person person) {
        return person.getAge() >= minAge && person.getAge() <= maxAge;
    }
}

public class SalarySpecification extends AbstractSpecification<Employee> {
    private double minSalary;
    private double maxSalary;
    
    public SalarySpecification(double minSalary, double maxSalary) {
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }
    
    @Override
    public boolean isSatisfiedBy(Employee employee) {
        double salary = employee.getSalary();
        return salary >= minSalary && salary <= maxSalary;
    }
}

public class DepartmentSpecification extends AbstractSpecification<Employee> {
    private String department;
    
    public DepartmentSpecification(String department) {
        this.department = department;
    }
    
    @Override
    public boolean isSatisfiedBy(Employee employee) {
        return department.equals(employee.getDepartment());
    }
}

public class ExperienceSpecification extends AbstractSpecification<Employee> {
    private int minYears;
    
    public ExperienceSpecification(int minYears) {
        this.minYears = minYears;
    }
    
    @Override
    public boolean isSatisfiedBy(Employee employee) {
        return employee.getYearsOfExperience() >= minYears;
    }
}
```

## Use Cases

### 1. Employee Filtering System

```java
public class EmployeeFilter {
    private Specification<Employee> specification;
    
    public EmployeeFilter(Specification<Employee> specification) {
        this.specification = specification;
    }
    
    public List<Employee> filter(List<Employee> employees) {
        return employees.stream()
                       .filter(specification::isSatisfiedBy)
                       .collect(Collectors.toList());
    }
    
    public static void main(String[] args) {
        // Create sample employees
        List<Employee> employees = Arrays.asList(
            new Employee("Alice", 30, "Engineering", 75000, 5),
            new Employee("Bob", 25, "Sales", 50000, 2),
            new Employee("Charlie", 35, "Engineering", 90000, 8),
            new Employee("Diana", 28, "HR", 60000, 3),
            new Employee("Eve", 40, "Engineering", 100000, 12)
        );
        
        // Create specifications
        Specification<Employee> engineeringSpec = new DepartmentSpecification("Engineering");
        Specification<Employee> salarySpec = new SalarySpecification(70000, 95000);
        Specification<Employee> experienceSpec = new ExperienceSpecification(5);
        
        // Combine specifications
        Specification<Employee> complexSpec = engineeringSpec
            .and(salarySpec)
            .and(experienceSpec);
        
        // Filter employees
        EmployeeFilter filter = new EmployeeFilter(complexSpec);
        List<Employee> filteredEmployees = filter.filter(employees);
        
        System.out.println("Engineering employees with salary 70k-95k and 5+ years experience:");
        filteredEmployees.forEach(System.out::println);
    }
}
```

### 2. Product Search System

```java
public class ProductSpecification extends AbstractSpecification<Product> {
    private Specification<Product> specification;
    
    public ProductSpecification(Specification<Product> specification) {
        this.specification = specification;
    }
    
    @Override
    public boolean isSatisfiedBy(Product product) {
        return specification.isSatisfiedBy(product);
    }
    
    public static Specification<Product> priceBetween(double min, double max) {
        return new AbstractSpecification<Product>() {
            @Override
            public boolean isSatisfiedBy(Product product) {
                return product.getPrice() >= min && product.getPrice() <= max;
            }
        };
    }
    
    public static Specification<Product> categoryEquals(String category) {
        return new AbstractSpecification<Product>() {
            @Override
            public boolean isSatisfiedBy(Product product) {
                return category.equals(product.getCategory());
            }
        };
    }
    
    public static Specification<Product> nameContains(String keyword) {
        return new AbstractSpecification<Product>() {
            @Override
            public boolean isSatisfiedBy(Product product) {
                return product.getName().toLowerCase().contains(keyword.toLowerCase());
            }
        };
    }
    
    public static Specification<Product> inStock() {
        return new AbstractSpecification<Product>() {
            @Override
            public boolean isSatisfiedBy(Product product) {
                return product.getStockQuantity() > 0;
            }
        };
    }
}

public class ProductSearchService {
    private List<Product> products;
    
    public ProductSearchService(List<Product> products) {
        this.products = products;
    }
    
    public List<Product> search(Specification<Product> specification) {
        return products.stream()
                      .filter(specification::isSatisfiedBy)
                      .collect(Collectors.toList());
    }
    
    public List<Product> advancedSearch(String keyword, String category, 
                                      double minPrice, double maxPrice, boolean inStockOnly) {
        Specification<Product> spec = ProductSpecification.nameContains(keyword)
            .and(ProductSpecification.categoryEquals(category))
            .and(ProductSpecification.priceBetween(minPrice, maxPrice));
        
        if (inStockOnly) {
            spec = spec.and(ProductSpecification.inStock());
        }
        
        return search(spec);
    }
}
```

### 3. User Validation System

```java
public class UserValidationService {
    private List<Specification<User>> rules;
    
    public UserValidationService() {
        this.rules = new ArrayList<>();
        initializeRules();
    }
    
    private void initializeRules() {
        rules.add(new EmailFormatSpecification());
        rules.add(new PasswordStrengthSpecification());
        rules.add(new AgeRequirementSpecification());
        rules.add(new UsernameUniquenessSpecification());
    }
    
    public ValidationResult validateUser(User user) {
        List<String> errors = new ArrayList<>();
        
        for (Specification<User> rule : rules) {
            if (!rule.isSatisfiedBy(user)) {
                errors.add(getErrorMessageForRule(rule));
            }
        }
        
        return new ValidationResult(errors.isEmpty(), errors);
    }
    
    private String getErrorMessageForRule(Specification<User> rule) {
        if (rule instanceof EmailFormatSpecification) {
            return "Invalid email format";
        } else if (rule instanceof PasswordStrengthSpecification) {
            return "Password does not meet strength requirements";
        } else if (rule instanceof AgeRequirementSpecification) {
            return "User must be at least 18 years old";
        } else if (rule instanceof UsernameUniquenessSpecification) {
            return "Username is already taken";
        }
        return "Validation failed";
    }
}

public class EmailFormatSpecification extends AbstractSpecification<User> {
    private static final String EMAIL_PATTERN = 
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    
    @Override
    public boolean isSatisfiedBy(User user) {
        return user.getEmail() != null && 
               user.getEmail().matches(EMAIL_PATTERN);
    }
}

public class PasswordStrengthSpecification extends AbstractSpecification<User> {
    @Override
    public boolean isSatisfiedBy(User user) {
        String password = user.getPassword();
        if (password == null || password.length() < 8) {
            return false;
        }
        
        // Check for at least one uppercase, one lowercase, and one digit
        return password.matches(".*[A-Z].*") && 
               password.matches(".*[a-z].*") && 
               password.matches(".*\\d.*");
    }
}

public class AgeRequirementSpecification extends AbstractSpecification<User> {
    @Override
    public boolean isSatisfiedBy(User user) {
        return user.getAge() >= 18;
    }
}

public class UsernameUniquenessSpecification extends AbstractSpecification<User> {
    private Set<String> existingUsernames;
    
    public UsernameUniquenessSpecification(Set<String> existingUsernames) {
        this.existingUsernames = existingUsernames;
    }
    
    @Override
    public boolean isSatisfiedBy(User user) {
        return user.getUsername() != null && 
               !existingUsernames.contains(user.getUsername());
    }
}

public class ValidationResult {
    private boolean valid;
    private List<String> errors;
    
    public ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = errors;
    }
    
    public boolean isValid() {
        return valid;
    }
    
    public List<String> getErrors() {
        return errors;
    }
}
```

## Advanced Features

### 1. Specification Builder

```java
public class SpecificationBuilder<T> {
    private List<Specification<T>> specifications;
    private List<String> operators; // "AND", "OR"
    
    public SpecificationBuilder() {
        this.specifications = new ArrayList<>();
        this.operators = new ArrayList<>();
    }
    
    public SpecificationBuilder<T> add(Specification<T> spec) {
        specifications.add(spec);
        return this;
    }
    
    public SpecificationBuilder<T> and() {
        operators.add("AND");
        return this;
    }
    
    public SpecificationBuilder<T> or() {
        operators.add("OR");
        return this;
    }
    
    public Specification<T> build() {
        if (specifications.isEmpty()) {
            throw new IllegalStateException("No specifications added");
        }
        
        Specification<T> result = specifications.get(0);
        
        for (int i = 0; i < operators.size(); i++) {
            Specification<T> next = specifications.get(i + 1);
            if ("AND".equals(operators.get(i))) {
                result = result.and(next);
            } else if ("OR".equals(operators.get(i))) {
                result = result.or(next);
            }
        }
        
        return result;
    }
}
```

### 2. Specification Repository

```java
public class SpecificationRepository<T> {
    private Map<String, Specification<T>> specifications;
    
    public SpecificationRepository() {
        this.specifications = new HashMap<>();
    }
    
    public void register(String name, Specification<T> specification) {
        specifications.put(name, specification);
    }
    
    public Specification<T> get(String name) {
        Specification<T> spec = specifications.get(name);
        if (spec == null) {
            throw new IllegalArgumentException("Specification not found: " + name);
        }
        return spec;
    }
    
    public Set<String> getAvailableSpecifications() {
        return new HashSet<>(specifications.keySet());
    }
    
    public Specification<T> combine(String... names) {
        if (names.length == 0) {
            throw new IllegalArgumentException("At least one specification name required");
        }
        
        Specification<T> result = get(names[0]);
        for (int i = 1; i < names.length; i++) {
            result = result.and(get(names[i]));
        }
        
        return result;
    }
}
```

### 3. Specification with Parameters

```java
public abstract class ParameterizedSpecification<T, P> extends AbstractSpecification<T> {
    protected P parameter;
    
    public ParameterizedSpecification(P parameter) {
        this.parameter = parameter;
    }
    
    public P getParameter() {
        return parameter;
    }
}

public class DynamicPriceSpecification extends ParameterizedSpecification<Product, PriceRange> {
    
    public DynamicPriceSpecification(PriceRange range) {
        super(range);
    }
    
    @Override
    public boolean isSatisfiedBy(Product product) {
        double price = product.getPrice();
        return price >= parameter.getMin() && price <= parameter.getMax();
    }
}

public class PriceRange {
    private double min;
    private double max;
    
    public PriceRange(double min, double max) {
        this.min = min;
        this.max = max;
    }
    
    public double getMin() { return min; }
    public double getMax() { return max; }
}
```

## Benefits

1. **Separation of Concerns**: Business rules are separated from domain objects
2. **Reusability**: Specifications can be reused across different contexts
3. **Composability**: Complex rules can be built from simple ones
4. **Testability**: Each specification can be tested independently
5. **Maintainability**: Business rules are centralized and easy to modify
6. **Readability**: Business logic is expressed declaratively

## Drawbacks

1. **Complexity**: Can add complexity for simple rules
2. **Performance**: Many specifications can impact performance
3. **Learning Curve**: Requires understanding of the pattern
4. **Over-engineering**: May be overkill for simple validation

## Related Patterns

- **Strategy**: Similar intent but different scope
- **Command**: Can be combined for rule execution
- **Composite**: Used for combining specifications
- **Builder**: Can be used to construct complex specifications

## Best Practices

1. **Keep Specifications Simple**: Each specification should have a single responsibility
2. **Use Meaningful Names**: Name specifications clearly
3. **Document Business Rules**: Clearly document what each specification validates
4. **Test Thoroughly**: Test specifications with various inputs
5. **Consider Performance**: Be aware of performance implications

## Example: Order Processing System

```java
public class OrderProcessingSystem {
    private SpecificationRepository<Order> orderSpecifications;
    
    public OrderProcessingSystem() {
        this.orderSpecifications = new SpecificationRepository<>();
        initializeSpecifications();
    }
    
    private void initializeSpecifications() {
        // Basic validations
        orderSpecifications.register("minimum_amount", 
            new MinimumAmountSpecification(10.0));
        orderSpecifications.register("maximum_amount", 
            new MaximumAmountSpecification(1000.0));
        orderSpecifications.register("valid_payment", 
            new ValidPaymentMethodSpecification());
        orderSpecifications.register("sufficient_stock", 
            new SufficientStockSpecification());
        orderSpecifications.register("valid_shipping", 
            new ValidShippingAddressSpecification());
        
        // Customer status checks
        orderSpecifications.register("good_customer", 
            new CustomerStatusSpecification("GOOD"));
        orderSpecifications.register("premium_customer", 
            new CustomerStatusSpecification("PREMIUM"));
        orderSpecifications.register("not_blacklisted", 
            new NotSpecification<>(new BlacklistedCustomerSpecification()));
    }
    
    public OrderProcessingResult processOrder(Order order) {
        // Basic validation
        Specification<Order> basicValidation = orderSpecifications.combine(
            "minimum_amount", "maximum_amount", "valid_payment", 
            "sufficient_stock", "valid_shipping"
        );
        
        if (!basicValidation.isSatisfiedBy(order)) {
            return new OrderProcessingResult(false, "Order validation failed");
        }
        
        // Customer-specific processing
        Specification<Order> customerValidation = orderSpecifications.combine(
            "not_blacklisted"
        );
        
        // Add premium customer benefits if applicable
        Specification<Order> premiumBenefits = orderSpecifications.combine(
            "premium_customer"
        );
        
        if (premiumBenefits.isSatisfiedBy(order)) {
            applyPremiumBenefits(order);
        }
        
        // Process the order
        return new OrderProcessingResult(true, "Order processed successfully");
    }
    
    private void applyPremiumBenefits(Order order) {
        // Apply premium customer benefits
        order.setShippingCost(0.0);
        order.addDiscount(5.0); // 5% additional discount
    }
}

public class MinimumAmountSpecification extends AbstractSpecification<Order> {
    private double minimumAmount;
    
    public MinimumAmountSpecification(double minimumAmount) {
        this.minimumAmount = minimumAmount;
    }
    
    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.getTotalAmount() >= minimumAmount;
    }
}

public class MaximumAmountSpecification extends AbstractSpecification<Order> {
    private double maximumAmount;
    
    public MaximumAmountSpecification(double maximumAmount) {
        this.maximumAmount = maximumAmount;
    }
    
    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.getTotalAmount() <= maximumAmount;
    }
}

public class ValidPaymentMethodSpecification extends AbstractSpecification<Order> {
    private static final Set<String> VALID_METHODS = 
        Set.of("CREDIT_CARD", "PAYPAL", "BANK_TRANSFER");
    
    @Override
    public boolean isSatisfiedBy(Order order) {
        return VALID_METHODS.contains(order.getPaymentMethod());
    }
}

public class SufficientStockSpecification extends AbstractSpecification<Order> {
    @Override
    public boolean isSatisfiedBy(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() > item.getProduct().getStockQuantity()) {
                return false;
            }
        }
        return true;
    }
}

public class ValidShippingAddressSpecification extends AbstractSpecification<Order> {
    @Override
    public boolean isSatisfiedBy(Order order) {
        Address address = order.getShippingAddress();
        return address != null && 
               address.getStreet() != null && !address.getStreet().trim().isEmpty() &&
               address.getCity() != null && !address.getCity().trim().isEmpty() &&
               address.getPostalCode() != null && !address.getPostalCode().trim().isEmpty() &&
               address.getCountry() != null && !address.getCountry().trim().isEmpty();
    }
}

public class CustomerStatusSpecification extends AbstractSpecification<Order> {
    private String requiredStatus;
    
    public CustomerStatusSpecification(String requiredStatus) {
        this.requiredStatus = requiredStatus;
    }
    
    @Override
    public boolean isSatisfiedBy(Order order) {
        return requiredStatus.equals(order.getCustomer().getStatus());
    }
}

public class BlacklistedCustomerSpecification extends AbstractSpecification<Order> {
    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.getCustomer().isBlacklisted();
    }
}

public class OrderProcessingResult {
    private boolean success;
    private String message;
    
    public OrderProcessingResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
}
```

## Conclusion

The Specification Pattern provides a powerful way to encapsulate and compose business rules. It's particularly useful in complex business domains where rules need to be combined, reused, and tested independently. The pattern promotes clean, maintainable code by separating business logic from domain objects.
