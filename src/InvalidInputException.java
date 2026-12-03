/**
 * Власне (перевіряване) виключення: некоректні вхідні дані для операції калькулятора.
 * Розширює Exception, тому його потрібно або перехопити, або оголосити через throws.
 */
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }
}
