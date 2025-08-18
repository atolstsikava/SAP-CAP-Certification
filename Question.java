import java.util.List;
import java.util.Set;

public class Question {
    private final String questionText;
    private final List<String> options;
    private final Set<Integer> correctAnswers;

    public Question(String questionText, List<String> options, Set<Integer> correctAnswers) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswers = correctAnswers;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public Set<Integer> getCorrectAnswers() {
        return correctAnswers;
    }
}
