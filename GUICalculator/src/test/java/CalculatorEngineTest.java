public final class CalculatorEngineTest {
    private static int checks;
    private static CalculatorEngine run(String keys) {
        CalculatorEngine e = new CalculatorEngine();
        for (String k : keys.split(" ")) e.press(k);
        return e;
    }
    private static void check(String expected, String keys) {
        String actual = run(keys).display();
        if (!expected.equals(actual)) throw new AssertionError(keys + ": expected " + expected + ", got " + actual);
        checks++;
    }
    public static void main(String[] args) {
        check("1025", "1 2 5 * 8 = + 2 5 =");
        check("0.3", "0 . 1 + 0 . 2 =");
        check("3", "8 - 5 =");
        check("12", "3 * 4 =");
        check("2.5", "5 / 2 =");
        check("0.3333333333333333", "1 / 3 =");
        check("Error", "1 / 0 =");
        check("7", "1 / 0 = 7");
        check("0", "1 / 0 = AC");
        check("1.2", "1 . . 2");
        check("0.5", ". 5");
        check("12", "1 2 3 DEL");
        check("0", "7 DEL");
        check("-8", "8 +/-");
        check("8", "8 +/- +/-");
        check("0.25", "2 5 %");
        check("0.0025", "2 5 % %");
        check("10", "2 + 3 + 5 =");
        check("6", "2 + * 3 =");
        check("8", "2 + 3 = =");
        check("4", "2 + =");
        check("9", "3 + 4 = 9");
        check("0", "8 + 9 AC");
        check("0", "0 0 0");
        check("1234567890123456", "1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7");
        check("0", "0 +/- DEL");
        check("1", "2 + 1 +/- =");
        check("200", "2 0 0 + 0 % =");
        CalculatorEngine e = run("2 + 3 =");
        e.recall("42"); e.press("+"); e.press("8"); e.press("=");
        if (!e.display().equals("50")) throw new AssertionError("Mode result recall");
        checks++;
        System.out.println(checks + " calculator checks passed.");
    }
}


