import java.util.Stack;   // Stack: used to hold operators temporarily during conversion
import java.util.Scanner; // Scanner: used to read input from the keyboard

// Converts infix expressions like A+B*C into postfix like ABC*+
public class InfixToPostfix {

    // Returns a number representing the priority of an operator
    // Higher number = done first (e.g. * before +)
    static int precedence(char op) {
        switch (op) {
            case '+':
            case '-': return 1; // lowest priority
            case '*':
            case '/': return 2; // medium priority
            case '^': return 3; // highest priority
            default:  return 0;
        }
    }

    // Returns true if the character is one of our supported operators
    static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^';
    }

    // Main conversion method — takes an infix string, returns a postfix string
    static String toPostfix(String infix) {
        StringBuilder output = new StringBuilder(); // this builds our final postfix result
        Stack<Character> stack = new Stack<>();      // stack holds operators until we know where they go

        for (int i = 0; i < infix.length(); i++) {
            char c = infix.charAt(i);

            if (c == ' ') continue; // ignore spaces

            if (Character.isLetterOrDigit(c)) {
                // Operands (A, B, 3, etc.) go straight to the output
                output.append(c);

            } else if (c == '(') {
                // Left bracket: push it as a marker on the stack
                stack.push(c);

            } else if (c == ')') {
                // Right bracket: pop and output everything until we hit the matching '('
                while (!stack.isEmpty() && stack.peek() != '(') {
                    output.append(stack.pop());
                }
                if (!stack.isEmpty()) {
                    stack.pop(); // discard the '(' — we don't output brackets
                } else {
                    throw new IllegalArgumentException("Mismatched parentheses: extra ')'");
                }

            } else if (isOperator(c)) {
                // Operator: before pushing, pop any operators on the stack that should go first
                // ^ is right-associative (A^B^C = A^(B^C)), all others are left-associative
                while (!stack.isEmpty() && isOperator(stack.peek())) {
                    int stackPrec   = precedence(stack.peek());
                    int currentPrec = precedence(c);
                    boolean leftAssoc = (c != '^'); // ^ is the only right-associative operator
                    if (leftAssoc ? stackPrec >= currentPrec : stackPrec > currentPrec) {
                        output.append(stack.pop()); // pop higher/equal priority operator to output
                    } else {
                        break;
                    }
                }
                stack.push(c); // now push the current operator onto the stack

            } else {
                throw new IllegalArgumentException("Invalid character: '" + c + "'");
            }
        }

        // End of expression: pop everything left on the stack to the output
        while (!stack.isEmpty()) {
            char top = stack.pop();
            if (top == '(') {
                throw new IllegalArgumentException("Mismatched parentheses: extra '('");
            }
            output.append(top);
        }

        return output.toString();
    }

    public static void main(String[] args) {

        // Test cases to verify the conversion works correctly
        String[] testCases = {
            "A+B",
            "A+B*C",
            "A*B+C*D",
            "(A+B)*C",
            "A+B*(C-D)",
            "A^B^C",
            "(A+B)*(C-D)/(E+F)",
            "3+4*2/(1-5)^2"
        };

        System.out.println("==============================================");
        System.out.println("       INFIX  →  POSTFIX  CONVERTER          ");
        System.out.println("==============================================");
        System.out.printf("%-25s  %s%n", "Infix Expression", "Postfix Expression");
        System.out.println("----------------------------------------------");

        for (String expr : testCases) {
            try {
                String postfix = toPostfix(expr);
                System.out.printf("%-25s  %s%n", expr, postfix);
            } catch (IllegalArgumentException e) {
                System.out.printf("%-25s  ERROR: %s%n", expr, e.getMessage());
            }
        }

        System.out.println("==============================================");

        // Let the user type their own expression
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nEnter your own infix expression (or 'quit' to exit):");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                break;
            }
            if (input.isEmpty()) continue;
            try {
                System.out.println("Postfix: " + toPostfix(input));
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }
}

