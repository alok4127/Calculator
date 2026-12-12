import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Expression-based scientific calculator, independent of the interface. */
final class ScientificEngine {
    private static final MathContext MC = new MathContext(16, RoundingMode.HALF_EVEN);
    private static final List<String> OPS = List.of("+", "-", "*", "/", "^", "root", "mod", "logbase");
    private static final List<String> FUNCTIONS = List.of("sin", "cos", "tan", "asin", "acos", "atan", "sinh", "cosh", "tanh", "asinh", "acosh", "atanh", "sqrt", "cbrt", "square", "cube", "recip", "ln", "log", "exp", "pow10", "fact", "abs", "neg", "percent", "floor", "ceil", "round");
    private final List<String> tokens = new ArrayList<>();
    private boolean degrees = true, entering, evaluated, error;
    private BigDecimal memory = BigDecimal.ZERO;
    private String result = "0", finished = "";

    boolean isDegrees() { return degrees; }
    boolean isError() { return error; }
    boolean hasMemory() { return memory.signum() != 0; }
    String display() { return result; }
    String expression() { return evaluated || error ? finished : render(tokens); }
    void toggleAngle() { degrees = !degrees; if (!evaluated && !error) preview(); }
    void load(String value) { clear(); tokens.add(value); result = value; evaluated = true; }
    private void clear() { tokens.clear(); entering = evaluated = error = false; result = "0"; finished = ""; }
    private String last() { return tokens.isEmpty() ? "" : tokens.get(tokens.size() - 1); }
    private boolean operand() { return !tokens.isEmpty() && !OPS.contains(last()) && !last().equals("("); }
    private void add(String token) { tokens.add(token); }
    private void replaceLast(String token) { tokens.set(tokens.size() - 1, token); }
    private void newValue() { if (evaluated || error) clear(); }
    private void continueValue() { if (error) clear(); evaluated = false; finished = ""; }
    private void multiplyIfNeeded() { if (operand()) add("*"); }

    void press(String key) {
        if (key.equals("AC")) { clear(); return; }
        if (key.equals("MC")) { memory = BigDecimal.ZERO; return; }
        if (key.equals("M+") || key.equals("M-") || key.equals("MS")) {
            if (!error) try {
                BigDecimal value = new BigDecimal(result);
                memory = key.equals("MS") ? value : key.equals("M+") ? memory.add(value, MC) : memory.subtract(value, MC);
            } catch (NumberFormatException ignored) { }
            return;
        }
        if (key.matches("[0-9.]")) { newValue(); digit(key); }
        else if (key.equals("MR") || key.equals("pi") || key.equals("e")) {
            newValue(); multiplyIfNeeded(); add(key.equals("MR") ? format(memory) : key); entering = false;
        } else if (error) return;
        else if (key.equals("DEL")) {
            if (evaluated) { clear(); return; }
            if (!tokens.isEmpty()) {
                if (entering && last().length() > 1) { String next = last().substring(0, last().length() - 1); if (next.equals("-")) next = "0"; replaceLast(next); }
                else { tokens.remove(tokens.size()-1); entering = !tokens.isEmpty() && last().matches("-?[0-9].*"); }
            }
            result = "0";
        } else if (key.equals("EE")) {
            if (entering && !last().contains("E")) replaceLast(last() + "E");
            else if (!operand()) { add("1E"); entering = true; }
        } else if (key.equals("+/-") && entering && last().contains("E")) {
            String s = last(); int i = s.indexOf('E') + 1;
            replaceLast(s.substring(0, i) + (s.substring(i).startsWith("-") ? s.substring(i+1) : "-" + s.substring(i)));
        } else if (key.equals("(")) {
            newValue(); multiplyIfNeeded(); add("("); entering = false;
        } else if (key.equals(")")) {
            if (operand() && tokens.stream().filter("("::equals).count() > tokens.stream().filter(")"::equals).count()) { add(")"); entering = false; }
        } else if (OPS.contains(key)) {
            continueValue();
            if (entering && last().endsWith("E") && (key.equals("+") || key.equals("-"))) { replaceLast(last()+key); preview(); return; }
            if (tokens.isEmpty()) add("0");
            if (OPS.contains(last())) replaceLast(key);
            else if (operand()) add(key);
            entering = false;
        } else if (key.equals("=")) {
            if (tokens.isEmpty() || evaluated) return;
            try {
                String expression = render(tokens);
                result = format(evaluate()); finished = expression + " =";
                tokens.clear(); add(result); evaluated = true; entering = false;
            } catch (ArithmeticException | IllegalArgumentException ex) { fail(ex); }
            return;
        } else {
            String fn = key.equals("+/-") ? "neg" : key.equals("%") ? "percent" : key;
            if (FUNCTIONS.contains(fn)) {
                continueValue();
                if (!operand()) add("0");
                add(fn); entering = false;
                try { evaluate(); } catch (IncompleteException ignored) { } catch (ArithmeticException | IllegalArgumentException ex) { fail(ex); return; }
            }
        }
        preview();
    }

    private void digit(String key) {
        if (!entering) { multiplyIfNeeded(); add(key.equals(".") ? "0." : key); entering = true; return; }
        String s = last();
        if (key.equals(".") && (s.contains(".") || s.contains("E"))) return;
        if (s.length() >= 23) return;
        replaceLast(s.equals("0") && !key.equals(".") ? key : s + key);
    }
    private void preview() {
        if (tokens.isEmpty()) { result = "0"; return; }
        if (entering) { result = last(); return; }
        try { result = format(evaluate()); } catch (ArithmeticException | IllegalArgumentException ignored) { }
    }
    private void fail(Exception ex) { finished = ex instanceof IncompleteException ? "Incomplete expression" : "Invalid operation or result"; result = "Error"; error = true; entering = evaluated = false; }
    private BigDecimal evaluate() { return new Parser(tokens).parse(); }
    private static String format(BigDecimal n) {
        n = n.round(MC).stripTrailingZeros();
        if (n.signum() == 0) return "0";
        return n.precision()-n.scale() > 16 || n.scale() > 24 ? n.toString() : n.toPlainString();
    }
    private static BigDecimal finite(double n) {
        if (!Double.isFinite(n)) throw new ArithmeticException("Domain or overflow");
        return BigDecimal.valueOf(n).round(new MathContext(15, RoundingMode.HALF_EVEN));
    }
    private BigDecimal function(String fn, BigDecimal a) {
        double x = a.doubleValue(), angle = degrees ? Math.toRadians(x) : x;
        return switch (fn) {
            case "neg" -> a.negate(); case "percent" -> a.movePointLeft(2);
            case "abs" -> a.abs(); case "square" -> a.multiply(a, MC); case "cube" -> a.pow(3, MC);
            case "recip" -> BigDecimal.ONE.divide(a, MC); case "sqrt" -> a.sqrt(MC);
            case "cbrt" -> finite(Math.cbrt(x));
            case "sin" -> finite(cleanTrig(Math.sin(angle))); case "cos" -> finite(cleanTrig(Math.cos(angle)));
            case "tan" -> { if (Math.abs(Math.cos(angle)) < 1e-15) throw new ArithmeticException(); yield finite(cleanTrig(Math.tan(angle))); }
            case "asin" -> finite(fromRadians(Math.asin(x))); case "acos" -> finite(fromRadians(Math.acos(x))); case "atan" -> finite(fromRadians(Math.atan(x)));
            case "sinh" -> finite(Math.sinh(x)); case "cosh" -> finite(Math.cosh(x)); case "tanh" -> finite(Math.tanh(x));
            case "asinh" -> finite(Math.copySign(Math.log(Math.abs(x) + Math.hypot(x, 1)), x));
            case "acosh" -> finite(Math.log(x + Math.sqrt(x*x-1))); case "atanh" -> finite(0.5*Math.log((1+x)/(1-x)));
            case "ln" -> finite(Math.log(x)); case "log" -> finite(Math.log10(x)); case "exp" -> finite(Math.exp(x)); case "pow10" -> finite(Math.pow(10, x));
            case "floor" -> a.setScale(0, RoundingMode.FLOOR); case "ceil" -> a.setScale(0, RoundingMode.CEILING); case "round" -> a.setScale(0, RoundingMode.HALF_UP);
            case "fact" -> { int n = a.intValueExact(); if (n < 0 || n > 170) throw new ArithmeticException(); BigDecimal f = BigDecimal.ONE; for (int i=2;i<=n;i++) f=f.multiply(BigDecimal.valueOf(i)); yield f.round(MC); }
            default -> throw new IllegalArgumentException(fn);
        };
    }
    private static double cleanTrig(double x) { if (Math.abs(x) < 1e-15) return 0; if (Math.abs(Math.abs(x)-1) < 1e-15) return Math.copySign(1,x); return x; }
    private double fromRadians(double radians) { return degrees ? Math.toDegrees(radians) : radians; }
    private static BigDecimal power(BigDecimal a, BigDecimal b) {
        try { int n = b.intValueExact(); if (n >= -999 && n <= 999) return a.pow(n, MC); } catch (ArithmeticException ignored) { }
        return finite(Math.pow(a.doubleValue(), b.doubleValue()));
    }
    private static final class IncompleteException extends IllegalArgumentException { }
    private final class Parser {
        private final List<String> items; private int i;
        Parser(List<String> items) { this.items=items; }
        String peek() { return i < items.size() ? items.get(i) : ""; }
        boolean take(String t) { if (!peek().equals(t)) return false; i++; return true; }
        BigDecimal parse() { BigDecimal n=sum(); if (i!=items.size()) throw new IllegalArgumentException(); return n; }
        BigDecimal sum() { BigDecimal n=product(); while (true) { if(take("+")) n=n.add(product(),MC); else if(take("-")) n=n.subtract(product(),MC); else return n; } }
        BigDecimal product() { BigDecimal n=exponent(); while (true) { if(take("*")) n=n.multiply(exponent(),MC); else if(take("/")) n=n.divide(exponent(),MC); else if(take("mod")) n=n.remainder(exponent(),MC); else return n; } }
        BigDecimal exponent() {
            BigDecimal n=atom();
            if(take("^")) return power(n,exponent());
            if(take("root")) { double degree=exponent().doubleValue(), x=n.doubleValue(); if (degree == 0) throw new ArithmeticException(); return finite(x < 0 && degree % 2 != 0 && degree == Math.rint(degree) ? -Math.pow(-x,1/degree) : Math.pow(x,1/degree)); }
            if(take("logbase")) { double base=exponent().doubleValue(); if (base <= 0 || base == 1 || n.signum() <= 0) throw new ArithmeticException(); return finite(Math.log(n.doubleValue())/Math.log(base)); }
            return n;
        }
        BigDecimal atom() {
            BigDecimal n;
            if(take("(")) { n=sum(); if(!take(")")) throw new IncompleteException(); }
            else if(take("pi")) n=BigDecimal.valueOf(Math.PI);
            else if(take("e")) n=BigDecimal.valueOf(Math.E);
            else { String t=peek(); if(t.isEmpty() || t.equals(")") || t.endsWith("E") || t.endsWith("E-") || t.endsWith("E+")) throw new IncompleteException(); i++; n=new BigDecimal(t); }
            while(FUNCTIONS.contains(peek())) n=function(items.get(i++),n);
            return n;
        }
    }
    private static String render(List<String> items) {
        List<String> parts = new ArrayList<>();
        for (String t : items) {
            String s = switch (t) { case "*" -> "×"; case "/" -> "÷"; case "-" -> "−"; case "pi" -> "π"; case "square" -> "²"; case "cube" -> "³"; case "fact" -> "!"; case "percent" -> "%"; case "neg" -> "neg"; case "sqrt" -> "√"; case "cbrt" -> "³√"; case "root" -> "ʸ√"; case "recip" -> "⁻¹"; default -> t; };
            parts.add(s);
        }
        return String.join(" ", parts);
    }
}


