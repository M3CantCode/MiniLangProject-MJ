import java.util.List;

public abstract class Expression {

    public static class Literal extends Expression {
        private final Object value;

        public Literal(Object value) {
            this.value = value;
        }

        public Object getValue() { return value; }

        @Override
        public String toString() { return String.valueOf(value); }
    }

    public static class Variable extends Expression {
        private final TOKEN name;

        public Variable(TOKEN name) {
            this.name = name;
        }

        public TOKEN getName() { return name; }

        @Override
        public String toString() { return name.getLexeme(); }
    }

    public static class Assign extends Expression {
        private final TOKEN name;
        private final Expression value;

        public Assign(TOKEN name, Expression value) {
            this.name = name;
            this.value = value;
        }

        public TOKEN getName() { return name; }
        public Expression getValue() { return value; }

        @Override
        public String toString() { return "(" + name.getLexeme() + " = " + value + ")"; }
    }

    public static class Unary extends Expression {
        private final TOKEN operator;
        private final Expression right;

        public Unary(TOKEN operator, Expression right) {
            this.operator = operator;
            this.right = right;
        }

        public TOKEN getOperator() { return operator; }
        public Expression getRight() { return right; }

        @Override
        public String toString() { return "(" + operator.getLexeme() + right + ")"; }
    }

    public static class Binary extends Expression {
        private final Expression left;
        private final TOKEN operator;
        private final Expression right;

        public Binary(Expression left, TOKEN operator, Expression right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        public Expression getLeft() { return left; }
        public TOKEN getOperator() { return operator; }
        public Expression getRight() { return right; }

        @Override
        public String toString() { return "(" + left + " " + operator.getLexeme() + " " + right + ")"; }
    }

    public static class Grouping extends Expression {
        private final Expression expression;

        public Grouping(Expression expression) {
            this.expression = expression;
        }

        public Expression getExpression() { return expression; }

        @Override
        public String toString() { return "(" + expression + ")"; }
    }

    public static class Call extends Expression {
        private final TOKEN callee;
        private final List<Expression> arguments;

        public Call(TOKEN callee, List<Expression> arguments) {
            this.callee = callee;
            this.arguments = arguments;
        }

        public TOKEN getCallee() { return callee; }
        public List<Expression> getArguments() { return arguments; }

        @Override
        public String toString() { return callee.getLexeme() + arguments; }
    }
}