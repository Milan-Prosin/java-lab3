/**
 * Калькулятор з базовими арифметичними операціями.
 * Кожен метод приймає два параметри типу double і повертає результат.
 *
 * Обробка виключень:
 *  - InvalidInputException - якщо аргумент не є скінченним числом (NaN, ±Infinity),
 *    а для sqrt - якщо число від'ємне;
 *  - ArithmeticException   - ділення на нуль та переповнення результату.
 */
public class Calculator {

    /** Перевірка вхідних значень: тільки скінченні числа. */
    private static void validate(double a, double b) throws InvalidInputException {
        if (Double.isNaN(a) || Double.isNaN(b)) {
            throw new InvalidInputException("аргумент не є числом (NaN).");
        }
        if (Double.isInfinite(a) || Double.isInfinite(b)) {
            throw new InvalidInputException("аргумент є нескінченністю (Infinity).");
        }
    }

    /** Результат має поміщатися в double, інакше - переповнення. */
    private static double checkResult(double result) {
        if (Double.isInfinite(result)) {
            throw new ArithmeticException("переповнення: результат виходить за межі double.");
        }
        return result;
    }

    public double add(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a + b);
    }

    public double subtract(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a - b);
    }

    public double multiply(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a * b);
    }

    /**
     * Ділення. Для double вираз a / 0.0 не кидає виключення (дає Infinity або NaN),
     * тому ділення на нуль перевіряємо явно і кидаємо ArithmeticException.
     */
    public double divide(double a, double b) throws InvalidInputException {
        validate(a, b);
        if (b == 0) {
            throw new ArithmeticException("ділення на нуль неможливо!");
        }
        return checkResult(a / b);
    }

    /** Додатково: квадратний корінь (використовує лише перше число, від'ємні заборонені). */
    public double sqrt(double a) throws InvalidInputException {
        validate(a, 0);
        if (a < 0) {
            throw new InvalidInputException("квадратний корінь з від'ємного числа (" + a + ") не існує.");
        }
        return Math.sqrt(a);
    }
}
