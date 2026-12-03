import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Головний клас: взаємодія з користувачем через консоль.
 * Запитує два числа та операцію, обробляє помилки в try-catch-finally.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        run(in, System.out);
    }

    /** Основний цикл. Винесений в окремий метод, щоб його можна було тестувати. */
    static void run(BufferedReader in, PrintStream out) throws IOException {
        Calculator calc = new Calculator();
        out.println("=== Калькулятор ===");
        boolean again = true;

        while (again) {
            try {
                double a = parseNumber(ask(in, out, "Введіть перше число: "));
                double b = parseNumber(ask(in, out, "Введіть друге число: "));
                String op = ask(in, out, "Операція (+, -, *, /, sqrt): ").trim();

                double result = execute(calc, a, b, op);
                out.println("Результат: " + format(result));
            } catch (NumberFormatException e) {
                out.println("Помилка: " + e.getMessage());
            } catch (InvalidInputException e) {
                out.println("Некоректні вхідні дані: " + e.getMessage());
            } catch (ArithmeticException e) {
                out.println("Арифметична помилка: " + e.getMessage());
            } catch (EOFException e) {
                out.println();
                out.println("Ввід завершено.");
                again = false;
            } finally {
                out.println("Обробку запиту завершено.");
            }

            if (again) {
                String answer = ask(in, out, "Продовжити? (т/н): ", true);
                again = answer != null && isYes(answer);
            }
        }
        out.println("До побачення!");
    }

    static double execute(Calculator calc, double a, double b, String op) throws InvalidInputException {
        switch (op) {
            case "+":    return calc.add(a, b);
            case "-":    return calc.subtract(a, b);
            case "*":    return calc.multiply(a, b);
            case "/":    return calc.divide(a, b);
            case "sqrt": return calc.sqrt(a);
            default:     throw new InvalidInputException("невідома операція «" + op + "».");
        }
    }

    /** Перетворює рядок на число (кома або крапка як роздільник). */
    static double parseNumber(String s) {
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new NumberFormatException("«" + s.trim() + "» не є числом. Введіть число.");
        }
    }

    static String format(double d) {
        if (d == Math.rint(d) && Math.abs(d) < 1e15) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    private static boolean isYes(String s) {
        String t = s.trim().toLowerCase();
        return t.equals("т") || t.equals("t") || t.equals("y") || t.equals("так") || t.equals("yes");
    }

    private static String ask(BufferedReader in, PrintStream out, String prompt) throws IOException {
        return ask(in, out, prompt, false);
    }

    /** Виводить запрошення і читає рядок. Кінець вводу: null (якщо allowNull) або EOFException. */
    private static String ask(BufferedReader in, PrintStream out, String prompt, boolean allowNull)
            throws IOException {
        out.print(prompt);
        out.flush();
        String line = in.readLine();
        if (line == null && !allowNull) {
            throw new EOFException("кінець вводу");
        }
        return line;
    }
}
