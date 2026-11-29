
// Class for representing a single token in the source code
public class TOKEN {
    private final TokenTypes type; // The type of token (e.g., IDENTIFIER, NUMBER, PLUS, etc.)
    private final String lexeme; // The actual string representation of the token (e.g., "x", "42", "+", etc.)
    private final Object literal; // The literal value of the token (e.g., 42 for a NUMBER token, "hello" for a STRING token, etc.)
    private final int line; // The line number in the source code where the token was found

    // Constructor
    public TOKEN(TokenTypes type, String lexeme, Object literal, int line) {
        this.type = type;
        this.lexeme = lexeme;
        this.literal = literal;
        this.line = line;
    }

    // Getters
    public TokenTypes getType() { return type; }
    public String getLexeme() { return lexeme; }
    public Object getLiteral() { return literal; }
    public int getLine() { return line; }


    // Override the toString method to provide a string representation of the token
    // Used for trace mode
    @Override
    public String toString() {
        if (type == TokenTypes.NUMBER || type == TokenTypes.IDENTIFIER
                || type == TokenTypes.STRING || type == TokenTypes  .BOOLEAN) {
            return "[TOKEN] " + type + " " + lexeme;
        }
        return "[TOKEN] " + type;
    }
} 