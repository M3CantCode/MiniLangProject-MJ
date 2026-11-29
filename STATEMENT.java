import java.util.List;

public class STATEMENT {

    private final List<TOKEN> statements;
    private String type;

    // Parsed AST fields
    private TOKEN name;              // used by let
    private Expression expression;   // used by let, display, if (condition), expression
    private STATEMENT thenBranch;    // used by if
    private STATEMENT elseBranch;    // used by if

    // Base constructor 
    public STATEMENT(String statementType, List<TOKEN> tokens) {
        this.statements = tokens;
        this.type = statementType;
    }

    // Constructor for let, display, and expression statements
    public STATEMENT(String statementType, List<TOKEN> tokens, TOKEN name, Expression expression) {
        this.statements = tokens;
        this.type = statementType;
        this.name = name;
        this.expression = expression;
    }

    // Constructor for if statements
    public STATEMENT(String statementType, List<TOKEN> tokens, Expression condition,
                     STATEMENT thenBranch, STATEMENT elseBranch) {
        this.statements = tokens;
        this.type = statementType;
        this.expression = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    public String getType() { return type; }
    public void setType(String s) { this.type = s; }
    public List<TOKEN> getTokens() { return statements; }
    public TOKEN getName() { return name; }
    public Expression getExpression() { return expression; }
    public STATEMENT getThenBranch() { return thenBranch; }
    public STATEMENT getElseBranch() { return elseBranch; }

    @Override
    public String toString() {
        return "[PARSE] " + type;
    }
}
