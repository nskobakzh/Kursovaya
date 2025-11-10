import java.util.Scanner;
import java.util.List;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SystemManager system = new SystemManager();

        // Загружаем все данные (users, questions, results)
        system.loadAll();

        // Создаём дефолтного админа, если ещё нет
        boolean adminExists = false;
        for (User u : system.listUsers()) {
            if (u.isAdmin && "admin".equalsIgnoreCase(u.login)) {
                adminExists = true;
                break;
            }
        }
        if (!adminExists) {
            system.register("Administrator", "admin", "123", true);
            System.out.println("Создан дефолтный админ admin / 123");
            system.loadUsers(); // обновить список
        }

        // Если в questions.json нет вопросов (пустой файл), добавим стандартный набор
        if (system.listSubjects().isEmpty()) {
            preloadQuestions(system);
            System.out.println("Загружены стандартные вопросы (20 на предмет).");
        }

        // Главное меню — регистрация/вход
        User current = null;
        while (current == null) {
            System.out.println("\n=== СИСТЕМА ТЕСТИРОВАНИЯ ===");
            System.out.println("1) Вход");
            System.out.println("2) Регистрация");
            System.out.println("0) Выход");
            System.out.print("Выберите: ");
            String cmd = sc.nextLine().trim();
            switch (cmd) {
                case "1":
                    System.out.print("Логин: "); String login = sc.nextLine().trim();
                    System.out.print("Пароль: "); String pass = sc.nextLine().trim();
                    current = system.login(login, pass);
                    if (current == null) System.out.println("Неверный логин/пароль.");
                    break;
                case "2":
                    System.out.print("Имя: "); String name = sc.nextLine().trim();
                    System.out.print("Логин: "); String newLogin = sc.nextLine().trim();
                    System.out.print("Пароль: "); String newPass = sc.nextLine().trim();
                    boolean ok = system.register(name, newLogin, newPass, false);
                    if (ok) System.out.println("Регистрация прошла успешно. Войдите в систему.");
                    else System.out.println("Регистрация не удалась. Логин может быть занят.");
                    break;
                case "0":
                    system.saveAll();
                    System.out.println("Выход.");
                    return;
                default:
                    System.out.println("Неверный выбор.");
            }
        }

        // Меню авторизованного пользователя
        while (true) {
            System.out.println("\n=== Меню (" + current.name + (current.isAdmin ? " / admin" : "") + ") ===");
            if (current.isAdmin) {
                System.out.println("1) Просмотреть все вопросы");
                System.out.println("2) Добавить вопрос");
                System.out.println("3) Удалить вопрос по индексу");
                System.out.println("4) Просмотреть все результаты");
                System.out.println("5) Просмотреть список пользователей");
                System.out.println("0) Выход");
                System.out.print("Выберите: ");
                String cmd = sc.nextLine().trim();
                switch (cmd) {
                    case "1":
                        system.listAllQuestions();
                        break;
                    case "2":
                        System.out.print("Предмет: "); String subject = sc.nextLine().trim();
                        System.out.print("Текст вопроса: "); String text = sc.nextLine().trim();
                        System.out.println("Ввод 4 вариантов (по одному на строке):");
                        String[] opts = new String[4];
                        for (int i = 0; i < 4; i++) {
                            System.out.print((i+1) + ": ");
                            opts[i] = sc.nextLine();
                        }
                        int correct = -1;
                        while (true) {
                            System.out.print("Номер правильного варианта (1-4): ");
                            try {
                                correct = Integer.parseInt(sc.nextLine().trim()) - 1;
                                if (correct >= 0 && correct < 4) break;
                            } catch (NumberFormatException ignored) {}
                            System.out.println("Неверный ввод.");
                        }
                        Question q = new Question(subject, text, Arrays.asList(opts[0], opts[1], opts[2], opts[3]), correct);
                        system.addQuestion(q, current);
                        break;
                    case "3":
                        system.listAllQuestions();
                        System.out.print("Введите индекс вопроса для удаления: ");
                        try {
                            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
                            system.removeQuestion(idx, current);
                        } catch (NumberFormatException e) {
                            System.out.println("Неверный индекс.");
                        }
                        break;
                    case "4":
                        system.showAllResults(current);
                        break;
                    case "5":
                        for (User u : system.listUsers()) {
                            System.out.println(u.name + " | " + u.login + " | " + (u.isAdmin ? "admin" : "user"));
                        }
                        break;
                    case "0":
                        system.saveAll();
                        System.out.println("Выход.");
                        return;
                    default:
                        System.out.println("Неверный выбор.");
                }
            } else {
                System.out.println("1) Пройти тест");
                System.out.println("2) Мои результаты");
                System.out.println("0) Выход");
                System.out.print("Выберите: ");
                String cmd = sc.nextLine().trim();
                switch (cmd) {
                    case "1":
                        List<String> subjects = system.listSubjects();
                        if (subjects.isEmpty()) {
                            System.out.println("Нет доступных тестов.");
                            break;
                        }
                        System.out.println("Доступные предметы:");
                        for (int i = 0; i < subjects.size(); i++) {
                            System.out.println((i+1) + ") " + subjects.get(i));
                        }
                        System.out.print("Выберите предмет: ");
                        try {
                            int s = Integer.parseInt(sc.nextLine().trim()) - 1;
                            if (s >= 0 && s < subjects.size()) {
                                system.takeTest(current, subjects.get(s), sc);
                            } else {
                                System.out.println("Неверный выбор.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Неверный ввод.");
                        }
                        break;
                    case "2":
                        system.showUserResults(current);
                        break;
                    case "0":
                        system.saveAll();
                        System.out.println("Выход.");
                        return;
                    default:
                        System.out.println("Неверный выбор.");
                }
            }
        }
    }

    // Загружаем стандартные 20 вопросов по каждому предмету, если questions.json пуст
    private static void preloadQuestions(SystemManager system) {
        // Математика 20
        String subject = "Математика";
        system.addQuestion(new Question(subject, "2+2=?", Arrays.asList("3","4","5","6"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "5-3=?", Arrays.asList("1","2","3","4"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "10*2=?", Arrays.asList("20","12","22","18"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Корень из 81?", Arrays.asList("7","8","9","10"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "12/4=?", Arrays.asList("2","3","4","6"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "7+8=?", Arrays.asList("14","15","16","13"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "15-6=?", Arrays.asList("9","8","7","6"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "3*5=?", Arrays.asList("15","10","12","18"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "100/5=?", Arrays.asList("15","20","25","18"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "9+10=?", Arrays.asList("18","19","20","21"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "6*6=?", Arrays.asList("36","35","34","32"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "20-4=?", Arrays.asList("14","15","16","17"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "8/2=?", Arrays.asList("3","4","5","6"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "11+7=?", Arrays.asList("17","18","19","20"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "14-9=?", Arrays.asList("5","6","7","4"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "5*5=?", Arrays.asList("20","25","30","15"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "45/5=?", Arrays.asList("8","9","10","11"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "13+12=?", Arrays.asList("24","25","26","27"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "18-7=?", Arrays.asList("10","11","12","13"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "7*3=?", Arrays.asList("20","21","22","19"), 1), new Admin("sys","sys","sys"));

        // Физика 20
        subject = "Физика";
        system.addQuestion(new Question(subject, "Скорость света в вакууме?", Arrays.asList("3*10^8 м/с","3*10^6 м/с","3*10^5 км/с","300 м/с"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Сила тяжести на Земле?", Arrays.asList("9.8 Н","9.8 м/с^2","10 Н","10 м/с^2"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Закон Ома формула?", Arrays.asList("V=IR","F=ma","E=mc^2","P=VI"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Единица электрического тока?", Arrays.asList("Вольт","Ампер","Ом","Кулон"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое ускорение?", Arrays.asList("Скорость","Изменение скорости","Сила","Масса"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Единица работы?", Arrays.asList("Джоуль","Ньютон","Ватт","Вольт"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что измеряет термометр?", Arrays.asList("Давление","Температуру","Силу","Массу"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Сила тока в цепи 2А, напряжение 10В. Сила тока?", Arrays.asList("20","10","2","5"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Магнитное поле создаёт?", Arrays.asList("Ток","Масса","Скорость","Сила"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Ускорение свободного падения?", Arrays.asList("9.8 м/с^2","10 м/с^2","8 м/с^2","9 м/с"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое энергия?", Arrays.asList("Масса","Способность совершать работу","Сила","Скорость"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Единица мощности?", Arrays.asList("Ватт","Ньютон","Джоуль","Ампер"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Закон Ньютона второй?", Arrays.asList("F=ma","V=IR","E=mc^2","P=VI"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Чему равно сопротивление резистора?", Arrays.asList("10 Ом","Неизвестно","Секунды","Ньютон"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое давление?", Arrays.asList("Сила на площадь","Скорость на время","Масса на ускорение","Энергия на работу"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Единица электрического заряда?", Arrays.asList("Вольт","Кулон","Ампер","Ньютон"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Скорость тела равно нулю, ускорение?", Arrays.asList("0","Неизвестно","Может быть","Отрицательное"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Какова формула кинетической энергии?", Arrays.asList("E=mc^2","E=1/2mv^2","F=ma","P=VI"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Единица индукции магнитного поля?", Arrays.asList("Тесла","Ватт","Ньютон","Джоуль"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Закон сохранения энергии?", Arrays.asList("E=mc^2","Полная энергия сохраняется","F=ma","V=IR"), 1), new Admin("sys","sys","sys"));

        // Информатика 20
        subject = "Информатика";
        system.addQuestion(new Question(subject, "Язык программирования для Android?", Arrays.asList("Python","Kotlin","C#","Swift"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое IDE?", Arrays.asList("Браузер","Редактор кода","Среда разработки","Компилятор"), 2), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Какая структура данных FIFO?", Arrays.asList("Стек","Очередь","Список","Дерево"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Базовая единица хранения информации?", Arrays.asList("Байт","Бит","Гигабайт","Нит"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое OOP?", Arrays.asList("Объектно-ориентированное программирование","Системное программирование","Процессорная оптимизация","Функциональное программирование"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое алгоритм?", Arrays.asList("Последовательность действий","Код","Программа","Система"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "HTML это язык?", Arrays.asList("Программирования","Разметки","Скриптов","Базы данных"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "CSS отвечает за?", Arrays.asList("Структуру","Стиль","Логику","Данные"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Java это?", Arrays.asList("Язык программирования","База данных","ОС","Редактор"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Python используется для?", Arrays.asList("Веб","Аналитики","AI","Все перечисленное"), 3), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое переменная?", Arrays.asList("Место в памяти","Тип данных","Функция","Класс"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Массив это?", Arrays.asList("Структура","Переменная","Цикл","Объект"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Функция это?", Arrays.asList("Код для выполнения задачи","Переменная","Массив","Объект"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Цикл for используется для?", Arrays.asList("Повторения","Условий","Сортировки","Функций"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Инкапсуляция в OOP это?", Arrays.asList("Скрытие данных","Наследование","Полиморфизм","Абстракция"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Полиморфизм это?", Arrays.asList("Разные формы","Скрытие","Наследование","Абстракция"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Наследование в OOP это?", Arrays.asList("Создание подкласса","Скрытие","Полиморфизм","Инкапсуляция"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Что такое компилятор?", Arrays.asList("Программа для перевода кода в машинный","Программа для хранения","Редактор","Интерпретатор"), 0), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "Git используется для?", Arrays.asList("Виртуализации","Контроля версий","Компиляции","Отладки"), 1), new Admin("sys","sys","sys"));
        system.addQuestion(new Question(subject, "SQL это?", Arrays.asList("Язык программирования","Язык запросов к БД","Среда разработки","ОС"), 1), new Admin("sys","sys","sys"));
    }
}
