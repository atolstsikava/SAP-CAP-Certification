import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class QuizPanel extends JPanel {
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private List<List<Integer>> userAnswers;
    private final JTextArea questionLabel;
    private final JPanel answersPanel;
    private final JButton nextButton;
    private final JButton prevButton;
    private final JLabel statusLabel;
    private final JPanel mainContentPanel; // Это новая панель для устранения дублирования

    public QuizPanel() {
        // Загрузка вопросов
        try {
            questions = QuestionLoader.loadQuestionsFromFile("quiz.txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при загрузке файла вопросов: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            questions = new ArrayList<>();
        }

        userAnswers = new ArrayList<>(questions.size());
        for (int i = 0; i < questions.size(); i++) {
            userAnswers.add(new ArrayList<>());
        }

        setLayout(new BorderLayout());

        // Главная панель, куда добавляется все содержимое, чтобы избежать дублирования
        mainContentPanel = new JPanel(new BorderLayout());
        add(mainContentPanel, BorderLayout.CENTER);

        // Заголовок вопроса
        questionLabel = new JTextArea(); // Создаем JTextArea
        questionLabel.setEditable(false); // Запрещаем редактирование
        questionLabel.setLineWrap(true); // Включаем перенос слов
        questionLabel.setWrapStyleWord(true); // Перенос по словам, а не по символам
        questionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        questionLabel.setBackground(mainContentPanel.getBackground()); // Устанавливаем фон такой же, как у родительской панели
        questionLabel.setBorder(BorderFactory.createEmptyBorder()); // Убираем границу JTextArea

        // Оборачиваем JTextArea в JScrollPane, чтобы обеспечить правильное отображение переноса.
        // Хотя для заголовка это может быть избыточно, это хорошая практика для JTextArea.
        // Если вы уверены, что не будет скроллбара, можно и без JScrollPane.
        // Однако для корректной работы с компоновщиками JTextArea часто ведет себя лучше внутри JScrollPane.
        JScrollPane scrollPane = new JScrollPane(questionLabel);
        scrollPane.setBorder(null); // Убираем границу с JScrollPane
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER); // Отключаем скроллбар
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // Отключаем скроллбар

        mainContentPanel.add(scrollPane, BorderLayout.NORTH);

        // Панель для вариантов ответов
        answersPanel = new JPanel();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));
        mainContentPanel.add(answersPanel, BorderLayout.CENTER);

        // Панель навигации и статуса
        JPanel bottomPanel = new JPanel(new BorderLayout());
        nextButton = new JButton("Далее");
        prevButton = new JButton("Назад");
        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel navPanel = new JPanel(new FlowLayout());
        navPanel.add(prevButton);
        navPanel.add(nextButton);

        bottomPanel.add(navPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // Добавляем слушателей к кнопкам
        nextButton.addActionListener(e -> {
            saveCurrentAnswers();
            if (currentQuestionIndex < questions.size() - 1) {
                currentQuestionIndex++;
                displayQuestion();
            } else {
                showResults();
            }
        });

        prevButton.addActionListener(e -> {
            saveCurrentAnswers();
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                displayQuestion();
            }
        });

        // Изначально отображаем первый вопрос
        if (!questions.isEmpty()) {
            displayQuestion();
        } else {
            questionLabel.setText("Файл вопросов пуст или не найден.");
            nextButton.setEnabled(false);
            prevButton.setEnabled(false);
        }
    }

    private void displayQuestion() {
        if (questions.isEmpty()) return;

        Question currentQuestion = questions.get(currentQuestionIndex);
        questionLabel.setText(currentQuestion.getQuestionText());

        answersPanel.removeAll();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));

        List<Integer> savedAnswers = userAnswers.get(currentQuestionIndex);
        boolean isSingleAnswer = currentQuestion.getCorrectAnswers().size() == 1;

        if (isSingleAnswer) {
            ButtonGroup buttonGroup = new ButtonGroup();
            for (int i = 0; i < currentQuestion.getOptions().size(); i++) {
                JRadioButton radioButton = new JRadioButton(currentQuestion.getOptions().get(i));
                if (savedAnswers.contains(i)) {
                    radioButton.setSelected(true);
                }
                answersPanel.add(radioButton);
                buttonGroup.add(radioButton);
            }
        } else {
            for (int i = 0; i < currentQuestion.getOptions().size(); i++) {
                JCheckBox checkBox = new JCheckBox(currentQuestion.getOptions().get(i));
                if (savedAnswers.contains(i)) {
                    checkBox.setSelected(true);
                }
                answersPanel.add(checkBox);
            }
        }

        updateStatus();
        revalidate();
        repaint();
    }

    private void saveCurrentAnswers() {
        if (questions.isEmpty()) return;

        Component[] components = answersPanel.getComponents();
        List<Integer> currentAnswers = new ArrayList<>();
        for (int i = 0; i < components.length; i++) {
            if (components[i] instanceof JCheckBox) {
                JCheckBox checkBox = (JCheckBox) components[i];
                if (checkBox.isSelected()) {
                    currentAnswers.add(i);
                }
            } else if (components[i] instanceof JRadioButton) {
                JRadioButton radioButton = (JRadioButton) components[i];
                if (radioButton.isSelected()) {
                    currentAnswers.add(i);
                }
            }
        }
        userAnswers.set(currentQuestionIndex, currentAnswers);
    }

    private void updateStatus() {
        statusLabel.setText(String.format("Вопрос %d из %d",
                currentQuestionIndex + 1, questions.size()));

        prevButton.setEnabled(currentQuestionIndex > 0);
        if (currentQuestionIndex == questions.size() - 1) {
            nextButton.setText("Завершить");
        } else {
            nextButton.setText("Далее");
        }
    }

    private void showResults() {
        saveCurrentAnswers();
        int correctCount = 0;

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            List<Integer> userAns = userAnswers.get(i);

            if (question.getCorrectAnswers().equals(userAns.stream()
                    .collect(Collectors.toSet()))) {
                correctCount++;
            }
        }

        double percentage = (questions.size() > 0) ?
                (double) correctCount / questions.size() * 100 : 0;

        String resultMessage = String.format(
                "Тест завершен!\nПравильных ответов: %d из %d\nПроцент: %.2f%%",
                correctCount, questions.size(), percentage);

        JOptionPane.showMessageDialog(this, resultMessage,
                "Результаты", JOptionPane.INFORMATION_MESSAGE);
    }
}