import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Evaluator {
    private final Environment environment;
    private final boolean trace;

    public Evaluator(boolean trace) {
        this.trace = trace;
        this.environment = new Environment(trace);
    }

    public void executeAll(List<STATEMENT> statements) {
        for (STATEMENT stmt : statements) {
            execute(stmt);
        }
    }

        // Validation/Formatting Helpers

    private double requireNumber(TOKEN token, Object value) {
        if (value instanceof Double d) return d;
        throw error(token, "Expected a number, got '" + formatValue(value) + "'.");
    }

    private boolean requireBoolean(TOKEN token, Object value) {
        if (value instanceof Boolean b) return b;
        throw error(token, "Expected a boolean, got '" + formatValue(value) + "'.");
    }

    private void requireArgCount(TOKEN callee, List<Double> args, int expected) {
        if (args.size() != expected) {
            throw error(callee, "Function '" + callee.getLexeme() + "' expects "
                    + expected + " argument(s), got " + args.size() + ".");
        }
    }

    private RuntimeException error(TOKEN token, String message) {
        return new RuntimeException("Error (line " + token.getLine() + "): " + message);
    }

    public static String formatValue(Object value) {
        if (value == null) return "null";
        if (value instanceof Double d) {
            if (d == 0.0) d = 0.0; // avoid printing "-0"
            if (d == Math.floor(d) && !Double.isInfinite(d)) {
                return String.valueOf((long) d.doubleValue());
            }
            return String.valueOf(d);
        }
        return value.toString();
    } // end of helpers

    // Statement Execution

    private void execute(STATEMENT stmt) {
        switch (stmt.getType()) {
            case "LetDeclaration" -> {
                Object value = evaluate(stmt.getExpression());
                environment.declare(stmt.getName(), value);
            }
            case "DisplayStatement" -> {
                Object value = evaluate(stmt.getExpression());
                System.out.println("Result: " + formatValue(value));
            }
            case "IfStatement" -> {
                Object condObj = evaluate(stmt.getExpression());
                if (!(condObj instanceof Boolean condition)) {
                    throw new RuntimeException("Error: Condition in 'if' statement must evaluate to a boolean.");
                }
                if (trace) {
                    System.out.println("[EVAL] if condition = " + condition
                            + " -> taking " + (condition ? "then" : "else") + " branch");
                }
                if (condition) {
                    execute(stmt.getThenBranch());
                } else if (stmt.getElseBranch() != null) {
                    execute(stmt.getElseBranch());
                }
            }
            case "ExpressionStatement" -> evaluate(stmt.getExpression());
            default -> throw new RuntimeException("Error: Unknown statement type '" + stmt.getType() + "'.");
        }
    }

    // Expression Evaluation 

    private Object evaluate(Expression expr) {
        if (expr instanceof Expression.Literal lit) {
            return lit.getValue();
        }
        if (expr instanceof Expression.Grouping group) {
            return evaluate(group.getExpression());
        }
        if (expr instanceof Expression.Variable varExpr) {
            return environment.get(varExpr.getName());
        }
        if (expr instanceof Expression.Assign assignExpr) {
            Object value = evaluate(assignExpr.getValue());
            environment.assign(assignExpr.getName(), value);
            return value;
        }
        if (expr instanceof Expression.Unary unaryExpr) {
            return evalUnary(unaryExpr);
        }
        if (expr instanceof Expression.Binary binaryExpr) {
            return evalBinary(binaryExpr);
        }
        if (expr instanceof Expression.Call callExpr) {
            return evalCall(callExpr);
        }
        throw new RuntimeException("Error: Unsupported expression node.");
    }

    private Object evalUnary(Expression.Unary expr) {
        Object right = evaluate(expr.getRight());
        TOKEN op = expr.getOperator();
        Object result = switch (op.getType()) {
            case MINUS -> -requireNumber(op, right);
            case PLUS -> requireNumber(op, right);
            case NOT -> !requireBoolean(op, right);
            default -> throw error(op, "Unknown unary operator '" + op.getLexeme() + "'.");
        };
        if (trace) {
            System.out.println("[EVAL] " + op.getLexeme() + formatValue(right) + " = " + formatValue(result));
        }
        return result;
    }

    private Object evalBinary(Expression.Binary expr) {
        TOKEN op = expr.getOperator();

        // Short-circuit logical operators
        if (op.getType() == TokenTypes.AND) {
            boolean left = requireBoolean(op, evaluate(expr.getLeft()));
            boolean result = left && requireBoolean(op, evaluate(expr.getRight()));
            if (trace) System.out.println("[EVAL] && = " + result);
            return result;
        }
        if (op.getType() == TokenTypes.OR) {
            boolean left = requireBoolean(op, evaluate(expr.getLeft()));
            boolean result = left || requireBoolean(op, evaluate(expr.getRight()));
            if (trace) System.out.println("[EVAL] || = " + result);
            return result;
        }

        Object left = evaluate(expr.getLeft());
        Object right = evaluate(expr.getRight());

        Object result = switch (op.getType()) {
            // Arithmetic
            case PLUS -> requireNumber(op, left) + requireNumber(op, right);
            case MINUS -> requireNumber(op, left) - requireNumber(op, right);
            case MULTIPLY -> requireNumber(op, left) * requireNumber(op, right);
            case DIVIDE -> {
                double divisor = requireNumber(op, right);
                if (divisor == 0.0) throw error(op, "Division by zero.");
                yield requireNumber(op, left) / divisor;
            }
            case MOD -> {
                double divisor = requireNumber(op, right);
                if (divisor == 0.0) throw error(op, "Division by zero.");
                yield requireNumber(op, left) % divisor;
            }
            case EXPONENT -> Math.pow(requireNumber(op, left), requireNumber(op, right));

            // Comparison
            case LESS -> requireNumber(op, left) < requireNumber(op, right);
            case LESS_EQUAL -> requireNumber(op, left) <= requireNumber(op, right);
            case GREATER -> requireNumber(op, left) > requireNumber(op, right);
            case GREATER_EQUAL -> requireNumber(op, left) >= requireNumber(op, right);

            // Equality
            case EQUALS -> Objects.equals(left, right);
            case NOT_EQUAL -> !Objects.equals(left, right);

            default -> throw error(op, "Unknown binary operator '" + op.getLexeme() + "'.");
        };

        if (trace) {
            System.out.println("[EVAL] " + formatValue(left) + " " + op.getLexeme()
                    + " " + formatValue(right) + " = " + formatValue(result));
        }
        return result;
    }

    private Object evalCall(Expression.Call expr) {
        TOKEN callee = expr.getCallee();
        String name = callee.getLexeme();

        List<Double> args = new ArrayList<>();
        for (Expression argExpr : expr.getArguments()) {
            args.add(requireNumber(callee, evaluate(argExpr)));
        }

        double result = switch (name) {
            case "abs" -> {
                requireArgCount(callee, args, 1);
                yield Math.abs(args.get(0));
            }
            case "sqrt" -> {
                requireArgCount(callee, args, 1);
                if (args.get(0) < 0) throw error(callee, "Cannot take square root of a negative number.");
                yield Math.sqrt(args.get(0));
            }
            case "min" -> {
                requireArgCount(callee, args, 2);
                yield Math.min(args.get(0), args.get(1));
            }
            case "max" -> {
                requireArgCount(callee, args, 2);
                yield Math.max(args.get(0), args.get(1));
            }
            case "pow" -> {
                requireArgCount(callee, args, 2);
                yield Math.pow(args.get(0), args.get(1));
            }
            // Custom team function: average(x, y)
            case "average" -> {
                requireArgCount(callee, args, 2);
                yield (args.get(0) + args.get(1)) / 2.0;
            }
            default -> throw error(callee, "Unknown function '" + name + "'.");
        };

        if (trace) {
            List<String> formattedArgs = args.stream().map(Evaluator::formatValue).toList();
            System.out.println("[EVAL] " + name + "(" + String.join(", ", formattedArgs)
                    + ") = " + formatValue(result));
        }
        return result;
    }


}
