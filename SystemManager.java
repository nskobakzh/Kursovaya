import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.*;

public class
SystemManager {
    private List<User> users = new ArrayList<>();
    private List<Question> questions = new ArrayList<>();
    private List<Result> results = new ArrayList<>();

    private final String USERS_FILE = "data/users.json";
    private final String QUESTIONS_FILE = "data/questions.json";
    private final String RESULTS_FILE = "data/results.json";

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public SystemManager() {
        // ничего
    }

    // ---Тут у нас загрузка и созхранение будет
    public void loadAll() {
        loadUsers();
        loadQuestions();
        loadResults();
    }

    public void saveAll() {
        saveUsers();
        saveQuestions();
        saveResults();
    }

    public void loadUsers() {
        try (Reader r = new FileReader(USERS_FILE)) {
            Type t = new TypeToken<List<User>>() {}.getType();
            List<User> loaded = gson.fromJson(r, t);
            users = loaded != null ? loaded : new ArrayList<>();
        } catch (IOException e) {
            users = new ArrayList<>();
        }
    }

    public void saveUsers() {
        try (Writer w = new FileWriter(USERS_FILE)) {
            gson.toJson(users, w);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения users.json: " + e.getMessage());
        }
    }

    public void loadQuestions() {
        try (Reader r = new FileReader(QUESTIONS_FILE)) {
            Type t = new TypeToken<List<Question>>() {}.getType();
            List<Question> loaded = gson.fromJson(r, t);
            questions = loaded != null ? loaded : new ArrayList<>();
        } catch (IOException e) {
            questions = new ArrayList<>();
        }
    }

    public void saveQuestions() {
        try (Writer w = new FileWriter(QUESTIONS_FILE)) {
            gson.toJson(questions, w);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения questions.json: " + e.getMessage());
        }
    }

    public void loadResults() {
        try (Reader r = new FileReader(RESULTS_FILE)) {
            Type t = new TypeToken<List<Result>>() {}.getType();
            List<Result> loaded = gson.fromJson(r, t);
            results = loaded != null ? loaded : new ArrayList<>();
        } catch (IOException e) {
            results = new ArrayList<>();
        }
    }

    public void saveResults() {
        try (Writer w = new FileWriter(RESULTS_FILE)) {
            gson.toJson(results, w);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения results.json: " + e.getMessage());
        }
    }

    // --- Работа с пользователями ---
    public boolean register(String name, String login, String password, boolean isAdmin) {
        if (login == null || password == null || login.trim().isEmpty()) return false;
        for (User u : users) {
            if (u.login.equalsIgnoreCase(login)) return false; // занято
        }
        User user = isAdmin ? new Admin(name, login, password) : new User(name, login, password, false);
        users.add(user);
        saveUsers();
        return true;
    }

    public User login(String login, String password) {
        for (User u : users) {
            if (u.login.equalsIgnoreCase(login) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }

    public List<User> listUsers() {
        return Collections.unmodifiableList(users);
    }

    // --- Вопросики ---
    public List<String> listSubjects() {
        Set<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : questions) set.add(q.subject);
        return new ArrayList<>(set);
    }

    public List<Question> getQuestionsBySubject(String subject) {
        List<Question> out = new ArrayList<>();
        for (Question q : questions) {
            if (q.subject.equalsIgnoreCase(subject)) out.add(q);
        }
        return out;
    }

    public void addQuestion(Question q, User byUser) {
        if (!authorizeAdmin(byUser)) {
            System.out.println("Доступ запрещён. Только админ может добавлять вопросы.");
            return;
        }
        questions.add(q);
        saveQuestions();
        System.out.println("Вопрос добавлен.");
    }

    public void removeQuestion(int index, User byUser) {
        if (!authorizeAdmin(byUser)) {
            System.out.println("Доступ запрещён. Только админ может удалять вопросы.");
            return;
        }
        if (index < 0 || index >= questions.size()) {
            System.out.println("Неверный индекс.");
            return;
        }
        questions.remove(index);
        saveQuestions();
        System.out.println("Вопрос удалён.");
    }

    public void listAllQuestions() {
        if (questions.isEmpty()) {
            System.out.println("Вопросов нет.");
            return;
        }
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            System.out.println((i+1) + ". [" + q.subject + "] " + q.question);
        }
    }

    private boolean authorizeAdmin(User u) {
        return u != null && u.isAdmin;
    }

    // --- Тесты и результаты ---
    public void takeTest(User user, String subject, Scanner sc) {
        if (user == null) {
            System.out.println("Пользователь не авторизован.");
            return;
        }
        if (user.isAdmin) {
            System.out.println("Админ не проходит тесты.");
            return;
        }
        List<Question> pool = getQuestionsBySubject(subject);
        if (pool.isEmpty()) {
            System.out.println("Вопросов по предмету нет.");
            return;
        }
        Test test = new Test(subject, pool);
        int score = test.run(sc);
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        Result r = new Result(user.name, subject, score, Math.min(5, pool.size()), ts);
        results.add(r);
        saveResults();
    }

    public void showAllResults(User byUser) {
        if (!authorizeAdmin(byUser)) {
            System.out.println("Доступ запрещён. Только админ может просматривать все результаты.");
            return;
        }
        if (results.isEmpty()) {
            System.out.println("Результатов нет.");
            return;
        }
        for (Result r : results) {
            System.out.println(r.date + " | " + r.userName + " | " + r.subject + " | " + r.score + "/" + r.total);
        }
    }

    public void showUserResults(User user) {
        if (user == null) return;
        boolean any = false;
        for (Result r : results) {
            if (r.userName.equals(user.name)) {
                System.out.println(r.date + " | " + r.subject + " | " + r.score + "/" + r.total);
                any = true;
            }
        }
        if (!any) System.out.println("У вас ещё нет результатов.");
    }
}
