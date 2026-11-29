// ----------
// MiniLang Project - CSC 220
//
// Authors: Melvin Kamgaing & Jonathan Mai
//
// Purpose:
// - Read and execute programs written in the custom MiniLang language from a text file.
// - Support arithmetic, boolean, and conditional expressions, variables, comments, and built-in/custom functions.
// - Detect and report lexical, syntax, and runtime errors with clear messages and an optional --trace debug mode.
//
// How It Works:
// - Lexer: Scans the source file character-by-character using DFAs to produce a list of tokens (skipping comments).
// - Parser: Uses recursive-descent parsing to validate grammar, enforce operator precedence/associativity, and build Statement/Expression ASTs.
// - Evaluator & Environment: Walks the parsed statements, tracks variables in a symbol table, evaluates expressions/functions, and prints outputs.
// ----------

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


public class MiniLang {
    public static void main(String[] args) {
        // File input
        if (args.length < 1) {

            // Example input: java MiniLang test.txt --trace (--trace is optional)
            System.out.println("To run you MiniLang program type: java MiniLang <source_file> [--trace]");
            return;
        }

        String filePath = args[0];
        boolean trace = args.length > 1 && args[1].equals("--trace");

        // Running code
        try {
            String source = Files.readString(Path.of(filePath));

            // Lexing
            Lexer lexer = new Lexer(source);
            List<TOKEN> tokens = lexer.scanTokens();
            if (trace) {
                for (TOKEN token : tokens) {
                    System.out.println(token);
                }
            }

            // Parsing
            Parser parser = new Parser(tokens, trace);
            List<STATEMENT> statements = parser.parse();
            if (trace) {
                System.out.println("--- Trace Mode ---");
                for (STATEMENT stmt : statements) {
                    System.out.println(stmt + " -> " + stmt.getExpression());
                }
                System.out.println("------------------");
            }

            // Evaluation
            Evaluator evaluator = new Evaluator(trace);
            evaluator.executeAll(statements);

        } catch (IOException e) {
            System.out.println("Error: Could not read file '" + filePath + "'.");
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}
