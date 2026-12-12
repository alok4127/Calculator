public final class ScientificEngineTest {
    private static int checks;
    private static ScientificEngine run(String keys) {
        ScientificEngine e = new ScientificEngine();
        for (String key : keys.split(" ")) { if (key.equals("RAD")) e.toggleAngle(); else e.press(key); }
        return e;
    }
    private static void equal(String expected, String keys) {
        String actual = run(keys).display();
        if (!actual.equals(expected)) throw new AssertionError(keys + ": expected " + expected + ", got " + actual);
        checks++;
    }
    private static void near(double expected, String keys) {
        double actual = Double.parseDouble(run(keys).display());
        if (Math.abs(actual-expected) > 1e-12*Math.max(1,Math.abs(expected))) throw new AssertionError(keys + ": expected " + expected + ", got " + actual);
        checks++;
    }
    public static void main(String[] args) {
        equal("14", "2 + 3 * 4 ="); equal("20", "( 2 + 3 ) * 4 =");
        equal("0.3", "0 . 1 + 0 . 2 ="); equal("512", "2 ^ 3 ^ 2 =");
        equal("64", "2 ^ ( 3 * 2 ) ="); equal("12", "3 ( 2 + 2 ) =");
        near(0.5, "3 0 sin ="); equal("1", "0 cos ="); equal("1", "4 5 tan =");
        near(30, "0 . 5 asin ="); near(Math.PI/3, "RAD 0 . 5 acos =");
        equal("0", "RAD pi sin ="); near(Math.E, "1 exp ="); near(1, "e ln =");
        equal("3", "1 0 0 0 log ="); equal("9", "8 1 sqrt ="); equal("-3", "2 7 +/- cbrt =");
        equal("25", "5 square ="); equal("125", "5 cube ="); equal("0.25", "4 recip =");
        equal("120", "5 fact ="); equal("1", "0 fact ="); equal("5", "5 +/- abs =");
        equal("2", "1 7 mod 5 ="); equal("0.25", "2 5 % ="); equal("100", "2 pow10 =");
        near(3, "2 7 root 3 ="); near(-3, "2 7 +/- root 3 ="); near(3, "8 logbase 2 =");
        equal("2000", "2 EE 3 ="); equal("0.002", "2 EE - 3 =");
        equal("3", "3 . 7 floor ="); equal("4", "3 . 2 ceil ="); equal("4", "3 . 5 round =");
        near(Math.sinh(1), "1 sinh ="); near(Math.cosh(1), "1 cosh ="); near(Math.tanh(1), "1 tanh =");
        near(1, "1 sinh asinh ="); near(1, "1 cosh acosh ="); near(1, "1 tanh atanh =");
        equal("10", "7 MS AC 3 M+ AC MR ="); equal("4", "7 MS AC 3 M- AC MR =");
        equal("0", "5 MS MC AC MR ="); equal("Error", "1 / 0 ="); equal("Error", "2 +/- sqrt =");
        equal("Error", "9 0 tan ="); equal("Error", "5 . 5 fact ="); equal("Error", "( 2 + 3 =");
        equal("9", "1 / 0 = 9"); equal("12", "1 2 3 DEL"); equal("5", "2 + 3 =");
        equal("10", "2 + 3 = * 2 ="); equal("8", "2 + * 4 =");
        System.out.println(checks + " scientific calculator checks passed.");
    }
}
