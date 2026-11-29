import java.util.HashMap;
import java.util.Map;

public class Environment {
    private final Map<String, Object> values = new HashMap<>();
    private final boolean trace;

    public Environment(boolean trace) {
        this.trace = trace;
    }

    // Check if a variable has already been declared
    public void declare(TOKEN name, Object value) {
        String varName = name.getLexeme();
        if (values.containsKey(varName)) {
            throw new RuntimeException("Error: Variable '" + varName + "' is already declared.");
        }
        values.put(varName, value);
        if (trace) {
            System.out.println("[ENV] Declare " + varName + " = " + Evaluator.formatValue(value));
        }
    }

    // Check if a value has been assigned to a variable
    public void assign(TOKEN name, Object value) {
        String varName = name.getLexeme();
        if (!values.containsKey(varName)) {
            throw new RuntimeException("Error: Variable '" + varName + "' has not been declared.");
        }
        values.put(varName, value);
        if (trace) {
            System.out.println("[ENV] Update " + varName + " = " + Evaluator.formatValue(value));
        }
    }

    // Check if a variable has has a "raw" value (the string representation of the value) assigned to it
    public Object get(TOKEN name) {
        String varName = name.getLexeme();
        if (!values.containsKey(varName)) {
            throw new RuntimeException("Error: Variable '" + varName + "' has not been declared.");
        }
        return values.get(varName);
    }
}
