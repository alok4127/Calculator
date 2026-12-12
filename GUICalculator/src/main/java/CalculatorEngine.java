import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** The calculator state machine, independent of Swing. */
public final class CalculatorEngine {
    private static final MathContext PRECISION = new MathContext(16, RoundingMode.HALF_EVEN);
    private static final int MAX_DIGITS = 16;
    private String input = "0", pending = "", repeat = "", expression = "";
    private BigDecimal left, lastRight;
    private boolean fresh = true, error;


    public String display() { return input; }
    public String expression() { return expression; }
    public boolean isError() { return error; }

    public void press(String key) {
        if (key.equals("AC")) { reset(); return; }
        if (error) {
            if (key.matches("[0-9.]")) reset();
            else return;
        }
        try {
            if (key.matches("[0-9]")) digit(key);
            else switch (key) {
                case "." -> decimal();
                case "+", "-", "*", "/" -> operator(key);
                case "=" -> equals();
                case "DEL" -> delete();
                case "+/-" -> unary(false);
                case "%" -> unary(true);
                default -> { }
            }
        } catch (ArithmeticException | NumberFormatException ex) {
            input = "Error";
            expression = "Cannot divide by zero or display this result";
            pending = repeat = "";
            left = lastRight = null;
            error = true;
            fresh = true;
        }
    }

    public void reset() {
        input = "0"; pending = repeat = expression = "";
        left = lastRight = null; fresh = true; error = false;
    }

    public void recall(String value) {
        reset();
        input = format(new BigDecimal(value));
        fresh = true;
        expression = "";
    }

    private void startEntry() {
        if (fresh || input.contains("E")) {
            input = "0";
            fresh = false;
            if (pending.isEmpty()) { expression = ""; repeat = ""; lastRight = null; }
        }
    }
    private void digit(String digit) {
        startEntry();
        if (input.replaceAll("[^0-9]", "").length() >= MAX_DIGITS) return;
        if (input.equals("0")) input = digit;
        else if (input.equals("-0")) input = "-" + digit;
        else input += digit;
    }
    private void decimal() {
        startEntry();
        if (!input.contains(".")) input += ".";
    }
    private void delete() {
        if (fresh || input.contains("E")) return;
        input = input.length() <= 1 ? "0" : input.substring(0, input.length() - 1);
        if (input.equals("-")) input = "0";
    }
    private void unary(boolean percent) {
        if (fresh && !pending.isEmpty()) input = "0";
        if (percent) input = format(value().movePointLeft(2));
        else if (input.startsWith("-")) input = input.substring(1);
        else input = "-" + input;
        fresh = false;
        if (pending.isEmpty()) { repeat = ""; lastRight = null; expression = ""; }
    }
    private BigDecimal value() { return new BigDecimal(input); }

    private void operator(String op) {
        if (!pending.isEmpty() && !fresh) {
            left = apply(left, value(), pending);
            input = format(left);
        } else if (pending.isEmpty()) left = value();
        pending = op;
        expression = format(left) + " " + symbol(op);
        repeat = ""; lastRight = null;
        fresh = true;
    }

    private void equals() {
        BigDecimal first, right;
        String op;
        if (!pending.isEmpty()) {
            first = left; right = value(); op = pending;
        } else if (!repeat.isEmpty()) {
            first = value(); right = lastRight; op = repeat;
        } else return;
        BigDecimal result = apply(first, right, op);
        expression = format(first) + " " + symbol(op) + " " + format(right) + " =";
        input = format(result);
        repeat = op; lastRight = right;
        pending = ""; left = null; fresh = true;
    }

    private static BigDecimal apply(BigDecimal a, BigDecimal b, String op) {
        return switch (op) {
            case "+" -> a.add(b, PRECISION);
            case "-" -> a.subtract(b, PRECISION);
            case "*" -> a.multiply(b, PRECISION);
            case "/" -> a.divide(b, PRECISION);
            default -> throw new IllegalArgumentException("Unknown operator");
        };
    }

    private static String format(BigDecimal number) {
        BigDecimal n = number.round(PRECISION).stripTrailingZeros();
        if (n.signum() == 0) return "0";
        if (n.precision() - n.scale() > 16 || n.scale() > 24) return n.toString();
        return n.toPlainString();
    }

    private static String symbol(String op) {
        return switch (op) { case "*" -> "\u00d7"; case "/" -> "\u00f7"; case "-" -> "\u2212"; default -> op; };
    }
}

