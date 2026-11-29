import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<TOKEN> tokens;
    private final boolean trace; 
    private int current = 0;     //the line we're currerntly on

    public Parser(List<TOKEN> tokens) {
        this(tokens, false);
    }

    public Parser(List<TOKEN> tokens, boolean trace) {
        this.tokens = tokens;
        this.trace = trace;
    }

    public List<STATEMENT> parse() {
        List<STATEMENT> statList = new ArrayList<>();
        while (!isAtEnd()) {
            statList.add(statement());
        }
        return statList;
    }

    // Token Stream helpers

    private boolean match(TokenTypes... types) {
        for (TokenTypes type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private TOKEN consume(TokenTypes type, String message) {
        if (check(type)) return advance();
        throw error(peek(), message);
    }

    private boolean check(TokenTypes type) {
        return !isAtEnd() && peek().getType() == type;
    }

    private TOKEN advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return current >= tokens.size() || peek().getType() == TokenTypes.EOF;
    }

    private TOKEN peek() { return tokens.get(current); }
    private TOKEN previous() { return tokens.get(current - 1); }

    private List<TOKEN> sliceTokens(int start) {
        return new ArrayList<>(tokens.subList(start, current));
    }

    private RuntimeException error(TOKEN token, String message) {
        return new RuntimeException("Error (line " + token.getLine() + "): " + message);
    }

    private void traceLog(String rule) {
        if (trace) {
            System.out.println("[PARSE] " + rule);
        }
    } // end of helpers

    // Statements

    private STATEMENT statement() {
        if (match(TokenTypes.LET)) return letStatement();
        if (match(TokenTypes.DISPLAY)) return displayStatement(true);
        if (match(TokenTypes.IF)) return ifStatement();
        return expressionStatement();
    }

    private STATEMENT letStatement() {
        int start = current - 1;
        traceLog("LetDeclaration");
        TOKEN name = consume(TokenTypes.IDENTIFIER, "Expected variable name after 'let'.");
        consume(TokenTypes.ASSIGN, "Expected '=' after variable name '" + name.getLexeme() + "'.");
        Expression initializer = expression();
        consume(TokenTypes.SEMICOLON, "Expected ';' after variable declaration.");
        return new STATEMENT("LetDeclaration", sliceTokens(start), name, initializer);
    }

    private STATEMENT displayStatement(boolean requireSemicolon) {
        int start = current - 1;
        traceLog("DisplayStatement");
        consume(TokenTypes.LPAREN, "Expected '(' after 'display'.");
        Expression value = expression();
        consume(TokenTypes.RPAREN, "Expected ')' after display expression.");
        if (requireSemicolon) {
            consume(TokenTypes.SEMICOLON, "Expected ';' after display statement.");
        } else {
            match(TokenTypes.SEMICOLON); // optional before 'else'
        }
        return new STATEMENT("DisplayStatement", sliceTokens(start), null, value);
    }

    private STATEMENT ifStatement() {
        int start = current - 1;
        traceLog("IfStatement");
        Expression condition = expression();
        match(TokenTypes.THEN); // 'then' is optional per project examples
        STATEMENT thenBranch = parseBranch(false);

        STATEMENT elseBranch = null;
        if (match(TokenTypes.ELSE)) {
            elseBranch = parseBranch(true);
        } else {
            match(TokenTypes.SEMICOLON);
        }
        return new STATEMENT("IfStatement", sliceTokens(start), condition, thenBranch, elseBranch);
    }

    private STATEMENT parseBranch(boolean requireSemicolon) {
        if (match(TokenTypes.DISPLAY)) {
            return displayStatement(requireSemicolon);
        }
        int start = current;
        Expression expr = expression();
        if (requireSemicolon) {
            consume(TokenTypes.SEMICOLON, "Expected ';' after conditional branch.");
        } else {
            match(TokenTypes.SEMICOLON);
        }
        return new STATEMENT("ExpressionStatement", sliceTokens(start), null, expr);
    }

    private STATEMENT expressionStatement() {
        int start = current;
        Expression expr = expression();
        consume(TokenTypes.SEMICOLON, "Expected ';' after expression.");
        return new STATEMENT("ExpressionStatement", sliceTokens(start), null, expr);
    } // end of statements

    // Expressions

    private Expression expression() {
        traceLog("Expression");
        return assignment();
    }

    private Expression assignment() {
        Expression expr = logicalOr();
        if (match(TokenTypes.ASSIGN)) {
            TOKEN equals = previous();
            Expression value = assignment(); // right-associative
            if (expr instanceof Expression.Variable varExpr) {
                return new Expression.Assign(varExpr.getName(), value);
            }
            throw error(equals, "Invalid assignment target.");
        }
        return expr;
    }

    private Expression logicalOr() {
        Expression expr = logicalAnd();
        while (match(TokenTypes.OR)) {
            TOKEN op = previous();
            Expression right = logicalAnd();
            expr = new Expression.Binary(expr, op, right);
        }
        return expr;
    }

    private Expression logicalAnd() {
        Expression expr = equality();
        while (match(TokenTypes.AND)) {
            TOKEN op = previous();
            Expression right = equality();
            expr = new Expression.Binary(expr, op, right);
        }
        return expr;
    }

    private Expression equality() {
        Expression expr = comparison();
        while (match(TokenTypes.EQUALS, TokenTypes.NOT_EQUAL)) {
            TOKEN op = previous();
            Expression right = comparison();
            expr = new Expression.Binary(expr, op, right);
        }
        return expr;
    }

    private Expression comparison() {
        Expression expr = addition();
        while (match(TokenTypes.LESS, TokenTypes.LESS_EQUAL, TokenTypes.GREATER, TokenTypes.GREATER_EQUAL)) {
            TOKEN op = previous();
            Expression right = addition();
            expr = new Expression.Binary(expr, op, right);
        }
        return expr;
    }

    private Expression addition() {
        Expression expr = multiplication();
        while (match(TokenTypes.PLUS, TokenTypes.MINUS)) {
            TOKEN op = previous();
            Expression right = multiplication();
            expr = new Expression.Binary(expr, op, right);
        }
        return expr;
    }

    private Expression multiplication() {
        Expression expr = exponentiation();
        while (match(TokenTypes.MULTIPLY, TokenTypes.DIVIDE, TokenTypes.MOD)) {
            TOKEN op = previous();
            Expression right = exponentiation();
            expr = new Expression.Binary(expr, op, right);
        }
        return expr;
    }

    private Expression exponentiation() {
        Expression left = unary();
        if (match(TokenTypes.EXPONENT)) {
            TOKEN op = previous();
            Expression right = exponentiation(); // recursive call for right-associativity
            return new Expression.Binary(left, op, right);
        }
        return left;
    }

    private Expression unary() {
        if (match(TokenTypes.MINUS, TokenTypes.PLUS, TokenTypes.NOT)) {
            TOKEN op = previous();
            Expression right = unary();
            return new Expression.Unary(op, right);
        }
        return primary();
    }

    private Expression primary() {
        if (match(TokenTypes.NUMBER, TokenTypes.STRING, TokenTypes.BOOLEAN)) {
            return new Expression.Literal(previous().getLiteral());
        }

        if (match(TokenTypes.IDENTIFIER)) {
            TOKEN name = previous();
            if (match(TokenTypes.LPAREN)) {
                return finishCall(name);
            }
            return new Expression.Variable(name);
        }

        if (match(TokenTypes.LPAREN)) {
            Expression expr = expression();
            consume(TokenTypes.RPAREN, "Expected ')' after expression.");
            return new Expression.Grouping(expr);
        }

        if (current > 0) {
            throw error(peek(), "Expected expression after '" + previous().getLexeme() + "'.");
        }
        throw error(peek(), "Expected expression.");
    }

    private Expression finishCall(TOKEN callee) {
        traceLog("FunctionCall " + callee.getLexeme());
        List<Expression> arguments = new ArrayList<>();
        if (!check(TokenTypes.RPAREN)) {
            do {
                arguments.add(expression());
            } while (match(TokenTypes.COMMA));
        }
        consume(TokenTypes.RPAREN, "Expected ')' after function arguments.");
        return new Expression.Call(callee, arguments);
    } // end of expressions


}
