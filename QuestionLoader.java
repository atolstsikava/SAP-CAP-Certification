import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuestionLoader {
    public static List<Question> loadQuestionsFromFile(String filename) throws IOException {
        List<Question> questions = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(filename));

        String currentQuestionText = null;
        List<String> currentOptions = new ArrayList<>();
        Set<Integer> currentCorrectAnswers = new HashSet<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                // Пустая строка - разделитель между вопросами
                if (currentQuestionText != null) {
                    questions.add(new Question(currentQuestionText, currentOptions, currentCorrectAnswers));
                }
                currentQuestionText = null;
                currentOptions = new ArrayList<>();
                currentCorrectAnswers = new HashSet<>();
                continue;
            }

            if (line.startsWith("Q:")) {
                // Новая секция вопроса
                if (currentQuestionText != null) { // Если есть предыдущий незавершённый вопрос
                    questions.add(new Question(currentQuestionText, currentOptions, currentCorrectAnswers));
                }
                String questionText = line.substring(2).trim();
                questionText = questionText.replaceFirst("^\\s*\\d+\\.\\s*", ""); // Удаляем нумерацию
                currentQuestionText = questionText;
                currentOptions = new ArrayList<>();
                currentCorrectAnswers = new HashSet<>();
            } else if (line.startsWith("A:")) {
                String answersStr = line.substring(2).trim();
                Set<Integer> finalCurrentCorrectAnswers = currentCorrectAnswers;
                Arrays.stream(answersStr.split(","))
                        .map(String::trim)
                        .forEach(idx -> {
                            try {
                                finalCurrentCorrectAnswers.add(Integer.parseInt(idx));
                            } catch (NumberFormatException e) {
                                // Игнорируем некорректные номера ответов
                            }
                        });
            } else if (line.startsWith("-") && currentQuestionText != null) {
                currentOptions.add(line.substring(1).trim());
            }
        }

        // Добавляем последний вопрос в файл, если он не заканчивается пустой строкой
        if (currentQuestionText != null) {
            questions.add(new Question(currentQuestionText, currentOptions, currentCorrectAnswers));
        }

        return questions;
    }
}