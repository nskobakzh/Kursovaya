import java.util.*;

public class Test {
    public String name;
    public List<Question> questions;

    public Test() {}

    public Test(String name, List<Question> questions) {
        this.name = name;
        this.questions = new ArrayList<>(questions);
    }

    // Возвращает набранные баллы. Использует сканнер для ввода.
    public int run(Scanner sc) {
        if (questions == null || questions.isEmpty()) {
            System.out.println("Тест пустой.");
            return 0;
        }

        // Рандом вопросов и берем 5 уникальных
        List<Question> pool = new ArrayList<>(questions);
        Collections.shuffle(pool);
        int take = Math.min(5, pool.size());
        List<Question> selected = pool.subList(0, take);

        int score = 0;
        for (int i = 0; i < selected.size(); i++) {
            Question q = selected.get(i);
            System.out.println("\nВопрос " + (i+1) + "/" + take + ": " + q.question);
            for (int j = 0; j < q.options.size(); j++) {
                System.out.println("  " + (j+1) + ") " + q.options.get(j));
            }

            int answer = -1;
            while (true) {
                System.out.print("Ваш ответ (введите номер варианта): ");
                String line = sc.nextLine();
                try {
                    answer = Integer.parseInt(line.trim()) - 1; //конвертируем к int учитывая индексацию
                    if (answer >= 0 && answer < q.options.size()) break;
                } catch (NumberFormatException ignored) {}
                System.out.println("Неверный ввод. Введите число от 1 до " + q.options.size());
            }
            if (answer == q.correctIndex) {
                System.out.println("Правильно!");
                score++;
            } else {
                System.out.println("Неправильно. Правильный ответ: " + (q.correctIndex + 1) + ") " + q.options.get(q.correctIndex));
            }
        }

        System.out.println("\nТест завершен. Результат: " + score + "/" + Math.min(5, questions.size()));
        return score;
    }
}
