import java.util.List;

public class Question {
    // Gson требует доступ к полям
    public String subject;
    public String question;
    public List<String> options;
    public int correctIndex; // 0-based

    //  конструктор без аргументов нужен для Gson
    public Question() {}

    public Question(String subject, String question, List<String> options, int correctIndex) {
        this.subject = subject;
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
    }
}
