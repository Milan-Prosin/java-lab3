import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

/**
 * Прості тести без зовнішніх бібліотек (запускаються як звичайна програма).
 * Покривають: ділення на нуль, неправильні вхідні дані (рядки замість чисел),
 * випадки власного виключення InvalidInputException, а також наскрізну роботу Main.
 */
public class CalculatorTests {

    interface Action {
        void run() throws Exception;
    }

    static int passed = 0;
    static int failed = 0;
    static final Calculator calc = new Calculator();

    static void report(boolean ok, String text) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + text);
    }

    static void assertEquals(String name, double expected, double actual) {
        report(Math.abs(expected - actual) < 1e-9, name + " -> " + actual + " (очікувалось " + expected + ")");
    }

    static void expectThrows(String name, Class<? extends Throwable> type, Action action) {
        try {
            action.run();
            report(false, name + " -> виключення не виникло, а очікувалось " + type.getSimpleName());
        } catch (Throwable t) {
            report(t.getClass() == type, name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    static String runMain(String input) throws Exception {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buf, true, StandardCharsets.UTF_8);
        Main.run(new BufferedReader(new StringReader(input)), out);
        return buf.toString(StandardCharsets.UTF_8);
    }

    static int count(String text, String part) {
        int n = 0, from = 0;
        while ((from = text.indexOf(part, from)) != -1) {
            n++;
            from += part.length();
        }
        return n;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("--- Нормальна робота ---");
        assertEquals("2 + 3", 5, calc.add(2, 3));
        assertEquals("-2.5 + 1", -1.5, calc.add(-2.5, 1));
        assertEquals("10 - 4", 6, calc.subtract(10, 4));
        assertEquals("6 * 7", 42, calc.multiply(6, 7));
        assertEquals("10 / 4", 2.5, calc.divide(10, 4));
        assertEquals("sqrt(16)", 4, calc.sqrt(16));
        assertEquals("sqrt(0)", 0, calc.sqrt(0));

        System.out.println("\n--- Ділення на нуль (ArithmeticException) ---");
        expectThrows("5 / 0", ArithmeticException.class, () -> calc.divide(5, 0));
        expectThrows("0 / 0", ArithmeticException.class, () -> calc.divide(0, 0));
        expectThrows("-3 / 0.0", ArithmeticException.class, () -> calc.divide(-3, 0.0));
        expectThrows("5 / -0.0", ArithmeticException.class, () -> calc.divide(5, -0.0));

        System.out.println("\n--- Власне виключення InvalidInputException ---");
        expectThrows("add(NaN, 1)", InvalidInputException.class, () -> calc.add(Double.NaN, 1));
        expectThrows("subtract(1, NaN)", InvalidInputException.class, () -> calc.subtract(1, Double.NaN));
        expectThrows("multiply(NaN, NaN)", InvalidInputException.class, () -> calc.multiply(Double.NaN, Double.NaN));
        expectThrows("divide(NaN, 2)", InvalidInputException.class, () -> calc.divide(Double.NaN, 2));
        expectThrows("add(Infinity, 1)", InvalidInputException.class, () -> calc.add(Double.POSITIVE_INFINITY, 1));
        expectThrows("divide(1, -Infinity)", InvalidInputException.class, () -> calc.divide(1, Double.NEGATIVE_INFINITY));
        expectThrows("sqrt(-4)", InvalidInputException.class, () -> calc.sqrt(-4));
        expectThrows("sqrt(NaN)", InvalidInputException.class, () -> calc.sqrt(Double.NaN));

        System.out.println("\n--- Переповнення результату ---");
        expectThrows("1e308 * 10", ArithmeticException.class, () -> calc.multiply(1e308, 10));
        expectThrows("MAX_VALUE + MAX_VALUE", ArithmeticException.class,
                () -> calc.add(Double.MAX_VALUE, Double.MAX_VALUE));

        System.out.println("\n--- Невірні вхідні дані: рядки замість чисел ---");
        expectThrows("parseNumber(\"abc\")", NumberFormatException.class, () -> Main.parseNumber("abc"));
        expectThrows("parseNumber(\"\")", NumberFormatException.class, () -> Main.parseNumber(""));
        expectThrows("parseNumber(\"12abc\")", NumberFormatException.class, () -> Main.parseNumber("12abc"));
        assertEquals("parseNumber(\"1,5\")", 1.5, Main.parseNumber("1,5"));
        assertEquals("parseNumber(\" 7 \")", 7, Main.parseNumber(" 7 "));

        System.out.println("\n--- Наскрізні тести Main (імітація введення) ---");
        String out;

        out = runMain("10\n0\n/\nн\n");
        report(out.contains("Арифметична помилка: ділення на нуль") && out.contains("Обробку запиту завершено."),
                "ввід 10, 0, /  -> повідомлення про ділення на нуль + finally");

        out = runMain("abc\nн\n");
        report(out.contains("«abc» не є числом") && out.contains("Обробку запиту завершено."),
                "ввід abc  -> повідомлення, що це не число + finally");

        out = runMain("5\nxyz\nн\n");
        report(out.contains("«xyz» не є числом"), "ввід 5, xyz  -> помилка для другого числа");

        out = runMain("-9\n0\nsqrt\nн\n");
        report(out.contains("Некоректні вхідні дані: квадратний корінь з від'ємного"),
                "ввід -9, 0, sqrt  -> InvalidInputException");

        out = runMain("NaN\n1\n+\nн\n");
        report(out.contains("Некоректні вхідні дані: аргумент не є числом (NaN)"),
                "ввід NaN, 1, +  -> InvalidInputException");

        out = runMain("1\n2\n^\nн\n");
        report(out.contains("Некоректні вхідні дані: невідома операція «^»"),
                "ввід 1, 2, ^  -> невідома операція (InvalidInputException)");

        out = runMain("6\n3\n/\nн\n");
        report(out.contains("Результат: 2"), "ввід 6, 3, /  -> Результат: 2");

        out = runMain("1\n1\n+\nт\n2\n2\n*\nн\n");
        report(out.contains("Результат: 2") && out.contains("Результат: 4")
                        && count(out, "Обробку запиту завершено.") == 2,
                "два запити поспіль -> два результати і два повідомлення finally");

        out = runMain("");
        report(out.contains("Ввід завершено."), "порожній ввід (EOF) -> програма коректно завершується");

        System.out.println("\nПідсумок: пройдено " + passed + ", провалено " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
