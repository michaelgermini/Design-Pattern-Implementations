# Interpreter Pattern

## Overview

The **Interpreter Pattern** provides a way to evaluate language grammar or expressions. This pattern is used to define a grammatical representation for a language and provides an interpreter to deal with this grammar.

## Intent

- Define a representation for a grammar
- Provide an interpreter for the grammar
- Evaluate expressions or sentences in a language
- Support extensible grammars
- Parse and execute domain-specific languages

## Structure

```
┌─────────────┐    ┌─────────────────┐
│   Client    │───▶│   Context       │
│             │    │                 │
└─────────────┘    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │   Expression    │
                    │                 │
                    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │TerminalExpression│
                    └─────────────────┘
                           │
                    ┌─────────────────┐
                    │NonTerminalExpr  │
                    └─────────────────┘
```

## Participants

- **AbstractExpression**: Declares an abstract interpret method
- **TerminalExpression**: Implements interpret for terminal symbols in the grammar
- **NonterminalExpression**: Implements interpret for nonterminal symbols
- **Context**: Contains information global to the interpreter
- **Client**: Builds the abstract syntax tree and initiates the interpretation

## Implementation

### Abstract Expression

```java
public abstract class Expression {
    public abstract boolean interpret(String context);
}
```

### Terminal Expressions

```java
public class TerminalExpression implements Expression {
    private String data;

    public TerminalExpression(String data) {
        this.data = data;
    }

    @Override
    public boolean interpret(String context) {
        return context.contains(data);
    }
}
```

### Non-Terminal Expressions

```java
public class AndExpression implements Expression {
    private Expression expr1;
    private Expression expr2;

    public AndExpression(Expression expr1, Expression expr2) {
        this.expr1 = expr1;
        this.expr2 = expr2;
    }

    @Override
    public boolean interpret(String context) {
        return expr1.interpret(context) && expr2.interpret(context);
    }
}

public class OrExpression implements Expression {
    private Expression expr1;
    private Expression expr2;

    public OrExpression(Expression expr1, Expression expr2) {
        this.expr1 = expr1;
        this.expr2 = expr2;
    }

    @Override
    public boolean interpret(String context) {
        return expr1.interpret(context) || expr2.interpret(context);
    }
}

public class NotExpression implements Expression {
    private Expression expr;

    public NotExpression(Expression expr) {
        this.expr = expr;
    }

    @Override
    public boolean interpret(String context) {
        return !expr.interpret(context);
    }
}
```

### Interpreter

```java
public class Interpreter {
    public static Expression buildInterpreterTree() {
        // Rule: (Java OR Python) AND (Senior OR Architect)
        Expression java = new TerminalExpression("Java");
        Expression python = new TerminalExpression("Python");
        Expression senior = new TerminalExpression("Senior");
        Expression architect = new TerminalExpression("Architect");

        Expression languages = new OrExpression(java, python);
        Expression positions = new OrExpression(senior, architect);

        return new AndExpression(languages, positions);
    }

    public static void main(String[] args) {
        Expression expression = buildInterpreterTree();

        System.out.println("INTERPRETER PATTERN DEMONSTRATION");
        System.out.println("==================================");

        // Test different scenarios
        String[] candidates = {
            "Java Senior Developer",
            "Python Architect",
            "JavaScript Developer",
            "Python Junior Developer",
            "Java Senior Architect"
        };

        for (String candidate : candidates) {
            boolean result = expression.interpret(candidate);
            System.out.println("Candidate: " + candidate);
            System.out.println("Matches criteria: " + result);
            System.out.println();
        }
    }
}
```

## Use Cases

### 1. Mathematical Expression Evaluator

```java
public abstract class MathExpression {
    public abstract int evaluate();
}

public class NumberExpression extends MathExpression {
    private int number;

    public NumberExpression(int number) {
        this.number = number;
    }

    @Override
    public int evaluate() {
        return number;
    }
}

public class AddExpression extends MathExpression {
    private MathExpression left;
    private MathExpression right;

    public AddExpression(MathExpression left, MathExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int evaluate() {
        return left.evaluate() + right.evaluate();
    }
}

public class SubtractExpression extends MathExpression {
    private MathExpression left;
    private MathExpression right;

    public SubtractExpression(MathExpression left, MathExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int evaluate() {
        return left.evaluate() - right.evaluate();
    }
}

public class MultiplyExpression extends MathExpression {
    private MathExpression left;
    private MathExpression right;

    public MultiplyExpression(MathExpression left, MathExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int evaluate() {
        return left.evaluate() * right.evaluate();
    }
}

public class MathInterpreter {
    public static MathExpression parseExpression(String expression) {
        // Simple parser for expressions like "2 + 3 * 4"
        // In a real implementation, this would be much more sophisticated
        String[] parts = expression.split(" ");

        if (parts.length == 1) {
            return new NumberExpression(Integer.parseInt(parts[0]));
        } else if (parts.length == 3) {
            MathExpression left = new NumberExpression(Integer.parseInt(parts[0]));
            MathExpression right = new NumberExpression(Integer.parseInt(parts[2]));
            String operator = parts[1];

            switch (operator) {
                case "+":
                    return new AddExpression(left, right);
                case "-":
                    return new SubtractExpression(left, right);
                case "*":
                    return new MultiplyExpression(left, right);
                default:
                    throw new IllegalArgumentException("Unknown operator: " + operator);
            }
        }

        throw new IllegalArgumentException("Invalid expression: " + expression);
    }

    public static void main(String[] args) {
        String[] expressions = {"5", "2 + 3", "10 - 4", "3 * 7"};

        for (String expr : expressions) {
            MathExpression mathExpr = parseExpression(expr);
            int result = mathExpr.evaluate();
            System.out.println(expr + " = " + result);
        }
    }
}
```

### 2. SQL Query Interpreter

```java
public interface SQLExpression {
    boolean interpret(Map<String, Object> record);
}

public class ColumnExpression implements SQLExpression {
    private String columnName;
    private Object expectedValue;

    public ColumnExpression(String columnName, Object expectedValue) {
        this.columnName = columnName;
        this.expectedValue = expectedValue;
    }

    @Override
    public boolean interpret(Map<String, Object> record) {
        Object actualValue = record.get(columnName);
        return expectedValue.equals(actualValue);
    }
}

public class AndCondition implements SQLExpression {
    private SQLExpression left;
    private SQLExpression right;

    public AndCondition(SQLExpression left, SQLExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Object> record) {
        return left.interpret(record) && right.interpret(record);
    }
}

public class OrCondition implements SQLExpression {
    private SQLExpression left;
    private SQLExpression right;

    public OrCondition(SQLExpression left, SQLExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Object> record) {
        return left.interpret(record) || right.interpret(record);
    }
}

public class GreaterThanCondition implements SQLExpression {
    private String columnName;
    private double threshold;

    public GreaterThanCondition(String columnName, double threshold) {
        this.columnName = columnName;
        this.threshold = threshold;
    }

    @Override
    public boolean interpret(Map<String, Object> record) {
        Object value = record.get(columnName);
        if (value instanceof Number) {
            return ((Number) value).doubleValue() > threshold;
        }
        return false;
    }
}

public class SQLInterpreter {
    public static SQLExpression parseWhereClause(String whereClause) {
        // Simple WHERE clause parser
        // Example: "department = 'Engineering' AND salary > 50000"

        if (whereClause.contains(" AND ")) {
            String[] parts = whereClause.split(" AND ");
            return new AndCondition(
                parseSimpleCondition(parts[0]),
                parseSimpleCondition(parts[1])
            );
        } else if (whereClause.contains(" OR ")) {
            String[] parts = whereClause.split(" OR ");
            return new OrCondition(
                parseSimpleCondition(parts[0]),
                parseSimpleCondition(parts[1])
            );
        } else {
            return parseSimpleCondition(whereClause);
        }
    }

    private static SQLExpression parseSimpleCondition(String condition) {
        condition = condition.trim();

        if (condition.contains(" > ")) {
            String[] parts = condition.split(" > ");
            return new GreaterThanCondition(parts[0], Double.parseDouble(parts[1]));
        } else if (condition.contains(" = ")) {
            String[] parts = condition.split(" = ");
            String column = parts[0];
            String value = parts[1].replace("'", "");
            return new ColumnExpression(column, value);
        }

        throw new IllegalArgumentException("Unsupported condition: " + condition);
    }

    public static void main(String[] args) {
        // Sample data
        List<Map<String, Object>> employees = Arrays.asList(
            Map.of("name", "Alice", "department", "Engineering", "salary", 60000.0),
            Map.of("name", "Bob", "department", "Sales", "salary", 45000.0),
            Map.of("name", "Charlie", "department", "Engineering", "salary", 55000.0)
        );

        // Parse WHERE clause
        SQLExpression condition = parseWhereClause("department = 'Engineering' AND salary > 50000");

        // Filter employees
        System.out.println("Employees matching: department = 'Engineering' AND salary > 50000");
        for (Map<String, Object> employee : employees) {
            if (condition.interpret(employee)) {
                System.out.println(employee.get("name"));
            }
        }
    }
}
```

### 3. Regular Expression Interpreter

```java
public abstract class RegexExpression {
    public abstract boolean match(String input, int position);
}

public class LiteralExpression extends RegexExpression {
    private char character;

    public LiteralExpression(char character) {
        this.character = character;
    }

    @Override
    public boolean match(String input, int position) {
        return position < input.length() && input.charAt(position) == character;
    }
}

public class ConcatenationExpression extends RegexExpression {
    private RegexExpression left;
    private RegexExpression right;

    public ConcatenationExpression(RegexExpression left, RegexExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean match(String input, int position) {
        // Try to match left expression
        for (int i = position; i <= input.length(); i++) {
            if (left.match(input, position)) {
                // If left matches, try right from the end position of left
                return right.match(input, i);
            }
        }
        return false;
    }
}

public class AlternationExpression extends RegexExpression {
    private RegexExpression left;
    private RegexExpression right;

    public AlternationExpression(RegexExpression left, RegexExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean match(String input, int position) {
        return left.match(input, position) || right.match(input, position);
    }
}

public class KleeneStarExpression extends RegexExpression {
    private RegexExpression expression;

    public KleeneStarExpression(RegexExpression expression) {
        this.expression = expression;
    }

    @Override
    public boolean match(String input, int position) {
        // Match zero or more occurrences
        if (position == input.length()) {
            return true; // Empty match
        }

        // Try matching one or more
        for (int i = position; i <= input.length(); i++) {
            if (!expression.match(input, position)) {
                break;
            }
            if (match(input, i)) {
                return true;
            }
        }

        return false;
    }
}

public class RegexInterpreter {
    public static RegexExpression parseRegex(String pattern) {
        // Very simple regex parser for demonstration
        // Only supports: literals, concatenation, alternation (|), and Kleene star (*)

        if (pattern.length() == 1) {
            return new LiteralExpression(pattern.charAt(0));
        }

        if (pattern.contains("|")) {
            int splitIndex = pattern.indexOf("|");
            RegexExpression left = parseRegex(pattern.substring(0, splitIndex));
            RegexExpression right = parseRegex(pattern.substring(splitIndex + 1));
            return new AlternationExpression(left, right);
        }

        if (pattern.endsWith("*")) {
            RegexExpression expr = parseRegex(pattern.substring(0, pattern.length() - 1));
            return new KleeneStarExpression(expr);
        }

        // Simple concatenation
        if (pattern.length() > 1) {
            RegexExpression left = new LiteralExpression(pattern.charAt(0));
            RegexExpression right = parseRegex(pattern.substring(1));
            return new ConcatenationExpression(left, right);
        }

        return new LiteralExpression(pattern.charAt(0));
    }

    public static void main(String[] args) {
        String[] patterns = {"ab", "a|b", "ab*", "a*b"};
        String[] testStrings = {"ab", "a", "b", "aab", "abbb", "aaab"};

        for (String pattern : patterns) {
            System.out.println("Pattern: " + pattern);
            RegexExpression regex = parseRegex(pattern);

            for (String test : testStrings) {
                boolean matches = regex.match(test, 0);
                System.out.println("  " + test + ": " + matches);
            }
            System.out.println();
        }
    }
}
```

## Advanced Features

### 1. Context-Aware Interpreter

```java
public class Context {
    private Map<String, Object> variables;
    private Map<String, Function> functions;

    public Context() {
        this.variables = new HashMap<>();
        this.functions = new HashMap<>();
    }

    public void setVariable(String name, Object value) {
        variables.put(name, value);
    }

    public Object getVariable(String name) {
        return variables.get(name);
    }

    public void setFunction(String name, Function function) {
        functions.put(name, function);
    }

    public Function getFunction(String name) {
        return functions.get(name);
    }
}

public interface Function {
    Object execute(Object... args);
}

public class VariableExpression extends Expression {
    private String variableName;

    public VariableExpression(String variableName) {
        this.variableName = variableName;
    }

    @Override
    public Object interpret(Context context) {
        return context.getVariable(variableName);
    }
}

public class FunctionCallExpression extends Expression {
    private String functionName;
    private List<Expression> arguments;

    public FunctionCallExpression(String functionName, List<Expression> arguments) {
        this.functionName = functionName;
        this.arguments = arguments;
    }

    @Override
    public Object interpret(Context context) {
        Function function = context.getFunction(functionName);
        if (function == null) {
            throw new RuntimeException("Function not found: " + functionName);
        }

        Object[] args = arguments.stream()
                                .map(expr -> expr.interpret(context))
                                .toArray();

        return function.execute(args);
    }
}
```

### 2. Parser Integration

```java
public class ExpressionParser {
    private List<Token> tokens;
    private int currentTokenIndex;

    public ExpressionParser(List<Token> tokens) {
        this.tokens = tokens;
        this.currentTokenIndex = 0;
    }

    public Expression parse() {
        return parseExpression();
    }

    private Expression parseExpression() {
        Expression left = parseTerm();

        while (hasMoreTokens() && isAddOperator(currentToken())) {
            Token operator = consumeToken();
            Expression right = parseTerm();

            if (operator.getValue().equals("+")) {
                left = new AddExpression(left, right);
            } else if (operator.getValue().equals("-")) {
                left = new SubtractExpression(left, right);
            }
        }

        return left;
    }

    private Expression parseTerm() {
        Expression left = parseFactor();

        while (hasMoreTokens() && isMultiplyOperator(currentToken())) {
            Token operator = consumeToken();
            Expression right = parseFactor();

            if (operator.getValue().equals("*")) {
                left = new MultiplyExpression(left, right);
            } else if (operator.getValue().equals("/")) {
                left = new DivideExpression(left, right);
            }
        }

        return left;
    }

    private Expression parseFactor() {
        Token token = consumeToken();

        if (token.getType() == TokenType.NUMBER) {
            return new NumberExpression(Double.parseDouble(token.getValue()));
        } else if (token.getType() == TokenType.IDENTIFIER) {
            return new VariableExpression(token.getValue());
        } else if (token.getValue().equals("(")) {
            Expression expr = parseExpression();
            expectToken(")"); // Consume closing parenthesis
            return expr;
        }

        throw new RuntimeException("Unexpected token: " + token);
    }

    private boolean hasMoreTokens() {
        return currentTokenIndex < tokens.size();
    }

    private Token currentToken() {
        return tokens.get(currentTokenIndex);
    }

    private Token consumeToken() {
        return tokens.get(currentTokenIndex++);
    }

    private void expectToken(String value) {
        Token token = consumeToken();
        if (!token.getValue().equals(value)) {
            throw new RuntimeException("Expected " + value + ", got " + token.getValue());
        }
    }

    private boolean isAddOperator(Token token) {
        return "+".equals(token.getValue()) || "-".equals(token.getValue());
    }

    private boolean isMultiplyOperator(Token token) {
        return "*".equals(token.getValue()) || "/".equals(token.getValue());
    }
}
```

### 3. Optimization Techniques

```java
public class OptimizedInterpreter extends Interpreter {
    private Map<String, Boolean> cache;

    public OptimizedInterpreter() {
        this.cache = new HashMap<>();
    }

    @Override
    public boolean interpret(String context) {
        String key = generateCacheKey(context);
        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        boolean result = super.interpret(context);
        cache.put(key, result);
        return result;
    }

    private String generateCacheKey(String context) {
        // Generate a key based on context and expression structure
        return context + "_" + getExpressionHash();
    }

    private String getExpressionHash() {
        // Generate a hash of the expression tree for caching
        return Integer.toString(expression.hashCode());
    }

    public void clearCache() {
        cache.clear();
    }

    public int getCacheSize() {
        return cache.size();
    }
}
```

## Benefits

1. **Extensibility**: Easy to add new grammar rules
2. **Modularity**: Each grammar rule is encapsulated
3. **Reusability**: Expressions can be reused in different contexts
4. **Maintainability**: Clear separation between grammar and interpretation
5. **Testability**: Each expression can be tested independently

## Drawbacks

1. **Performance**: Can be slow for complex grammars
2. **Complexity**: Complex grammars lead to complex interpreter trees
3. **Memory Usage**: Expression trees can consume significant memory
4. **Debugging**: Difficult to debug complex expression trees

## Related Patterns

- **Composite**: Often used together for expression trees
- **Visitor**: Can traverse and interpret expression trees
- **Command**: Similar intent but different scope
- **State**: Can be used for parsing state machines

## Best Practices

1. **Keep Grammars Simple**: Start with simple grammars and expand gradually
2. **Use Memoization**: Cache results for expensive operations
3. **Optimize Expression Trees**: Prune and optimize expression trees
4. **Handle Errors Gracefully**: Provide meaningful error messages
5. **Document Grammar Rules**: Clearly document grammar specifications

## Example: Simple Programming Language Interpreter

```java
public abstract class Statement {
    public abstract void execute(Context context);
}

public class AssignmentStatement extends Statement {
    private String variable;
    private Expression expression;

    public AssignmentStatement(String variable, Expression expression) {
        this.variable = variable;
        this.expression = expression;
    }

    @Override
    public void execute(Context context) {
        Object value = expression.evaluate(context);
        context.setVariable(variable, value);
    }
}

public class IfStatement extends Statement {
    private Expression condition;
    private Statement thenBranch;
    private Statement elseBranch;

    public IfStatement(Expression condition, Statement thenBranch, Statement elseBranch) {
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    @Override
    public void execute(Context context) {
        if ((Boolean) condition.evaluate(context)) {
            thenBranch.execute(context);
        } else if (elseBranch != null) {
            elseBranch.execute(context);
        }
    }
}

public class PrintStatement extends Statement {
    private Expression expression;

    public PrintStatement(Expression expression) {
        this.expression = expression;
    }

    @Override
    public void execute(Context context) {
        Object value = expression.evaluate(context);
        System.out.println(value);
    }
}

public class Program {
    private List<Statement> statements;

    public Program(List<Statement> statements) {
        this.statements = statements;
    }

    public void execute(Context context) {
        for (Statement statement : statements) {
            statement.execute(context);
        }
    }
}

public class SimpleLanguageInterpreter {
    public static void main(String[] args) {
        Context context = new Context();

        // Sample program: x = 5; if (x > 3) print("Big") else print("Small")
        List<Statement> statements = Arrays.asList(
            new AssignmentStatement("x", new NumberExpression(5)),
            new IfStatement(
                new GreaterThanExpression(new VariableExpression("x"), new NumberExpression(3)),
                new PrintStatement(new StringExpression("Big")),
                new PrintStatement(new StringExpression("Small"))
            )
        );

        Program program = new Program(statements);
        program.execute(context);
    }
}
```

## Conclusion

The Interpreter Pattern is essential for implementing domain-specific languages and parsing complex grammars. It's particularly useful in scenarios involving custom query languages, mathematical expressions, or domain-specific rule engines where you need to interpret and execute structured commands or expressions.
