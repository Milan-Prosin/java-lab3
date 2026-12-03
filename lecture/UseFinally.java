// Лекція 6, слайд 14: блок finally
// Зміни відносно слайда: додано import java.sql.SQLException та рядок throw,
// бо без нього код не компілюється ("exception SQLException is never thrown in body of try").
import java.sql.SQLException;

class UseFinally {
    public static void main(String[] args) {
        try {
            // Відкриття з'єднання з базою даних
            // Випадковий код, що може викликати помилку
            throw new SQLException("імітація збою бази даних"); // додано для демонстрації
        } catch (SQLException e) {
            System.out.println("Помилка при доступі до бази даних.");
        } finally {
            // Закриття з'єднання з базою даних
            System.out.println("З'єднання з базою даних закрито.");
        }
    }
}
