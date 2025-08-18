import javax.swing.*;
import java.awt.*;

public class QuizApp {

    public static void main(String[] args) {
        // Создаем и запускаем приложение в потоке обработки событий Swing
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Приложение для тестирования");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);

            QuizPanel quizPanel = new QuizPanel();
            frame.add(quizPanel);

            frame.setVisible(true);
        });
    }
}