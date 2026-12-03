// Лекція 6, слайд 6: кілька блоків catch
public class Slide6Demo {
    public static void main(String[] args) {
        String input = "abc"; // некоректні дані
        try {
            int numberOfApplications = Integer.parseInt(input);
            // код для обробки заявок
        } catch (NumberFormatException e) {
            System.out.println("Помилка: некоректний формат даних. Введіть число.");
        } catch (Exception e) {
            System.out.println("Невідома помилка: " + e.getMessage());
        }
    }
}
