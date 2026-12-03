// Лекція 6, слайд 15: ключове слово throws
// Зміни відносно слайда: додано import java.sql.SQLException та рядок throw у методі,
// щоб було видно роботу catch (на слайді тіло методу порожнє).
import java.sql.SQLException;

class DatabaseManager {
    public static void main(String[] args) {
        try {
            connectToDatabase();
        } catch (SQLException e) {
            System.out.println("Помилка підключення до бази даних.");
        }
    }

    public static void connectToDatabase() throws SQLException {
        // Код, що може викликати SQLException
        throw new SQLException("сервер недоступний"); // додано для демонстрації
    }
}
