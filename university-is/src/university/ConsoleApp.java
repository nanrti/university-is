package university;

import java.io.Console;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Ввод и вывод данных. */
public class ConsoleApp {
    private static final String MENU = """

             1 Принять сотрудника          7 Записать участие в проекте
             2 Создать факультет           8 Изменить статус проекта
             3 Добавить кафедру            9 Создать курс
             4 Назначить декана           10 Назначить преподавателя на курс
             5 Прикрепить к кафедре       11 Сведения об университете
             6 Создать проект             12 Загрузить пример
             0 Выход""";

    private final University university = new University("Университетская информационная система");
    private final Scanner in;

    public ConsoleApp() {
        Console console = System.console();
        Charset charset = console != null ? console.charset() : StandardCharsets.UTF_8;
        in = new Scanner(System.in, charset);
    }

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    public void run() {
        System.out.println(MENU);
        while (true) {
            try {
                int command = askInt("\nКоманда (0-12)");
                if (command == 0) break;
                execute(command);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (NoSuchElementException e) {
                break;   // ввод закончился
            }
        }
        System.out.println("Работа завершена.");
    }

    private void execute(int command) {
        switch (command) {
            case 1 -> hire();
            case 2 -> university.createFaculty(ask("Факультет"), askInt("Код декана"),
                    ask("Первая кафедра"), ask("Адрес"));
            case 3 -> university.addInstitute(ask("Факультет"), ask("Кафедра"), ask("Адрес"));
            case 4 -> university.appointDean(ask("Факультет"), askInt("Код сотрудника"));
            case 5 -> university.attachToInstitute(askInt("Код сотрудника"), ask("Кафедра"));
            case 6 -> university.createProject(ask("Проект"), askDate("Начало"), askDate("Окончание"),
                    askInt("Код первого участника"), askInt("Часы"));
            case 7 -> university.addParticipation(ask("Проект"), askInt("Код сотрудника"), askInt("Часы"));
            case 8 -> {
                String status = university.changeProjectStatus(ask("Проект"),
                        askInt("1 начать, 2 приостановить, 3 возобновить, 4 завершить, 5 отменить"));
                System.out.println("Статус: " + status);
            }
            case 9 -> university.createCourse(askInt("Номер курса"), ask("Название"),
                    askHours("Часов в неделю"), askInt("Код преподавателя"));
            case 10 -> university.assignLecturer(askInt("Номер курса"), askInt("Код преподавателя"));
            case 11 -> System.out.print(university.getReport());
            case 12 -> loadExample();
            default -> throw new IllegalArgumentException("Нет такой команды");
        }
        if (command != 11) System.out.println("Выполнено.");
    }

    private void hire() {
        int type = askInt("Тип: 1 администрация, 2 научный сотрудник, 3 преподаватель");
        if (type < 1 || type > 3) throw new IllegalArgumentException("Тип от 1 до 3");
        int ssNo = askInt("Социальный код");
        String name = ask("Имя");
        String email = ask("E-mail");
        if (type == 1) {
            university.hireAdministrative(ssNo, name, email);
            return;
        }
        String field = ask("Область исследований");
        String institute = ask("Кафедра");
        if (type == 2) university.hireAssociate(ssNo, name, email, field, institute);
        else university.hireLecturer(ssNo, name, email, field, institute);
    }

    private void loadExample() {
        if (!university.isEmpty()) throw new IllegalArgumentException("Пример загружается только в пустую систему");
        String faculty = "Компьютерные науки";
        university.hireAdministrative(100, "Орлова Мария", "orlova@uni.example");
        university.createFaculty(faculty, 100, "Программирование", "Университетская пл., 1");
        university.addInstitute(faculty, "Информационные системы", "Университетская пл., 1, ауд. 305");
        university.hireLecturer(201, "Соколов Игорь", "sokolov@uni.example", "Базы данных", "Информационные системы");
        university.hireLecturer(202, "Белова Анна", "belova@uni.example", "Компиляторы", "Программирование");
        university.hireAssociate(301, "Громов Денис", "gromov@uni.example", "Анализ данных", "Программирование");
        university.createProject("Умное расписание", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 5, 31), 301, 120);
        university.addParticipation("Умное расписание", 201, 40);
        university.createCourse(1, "Проектирование ИС", 4, 201);
        university.createCourse(2, "Языки программирования", 6, 202);
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        String line = in.nextLine().strip();
        if (System.console() == null) System.out.println(line);   // эхо при вводе из файла
        return line;
    }

    private int askInt(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Нужно целое число");
        }
    }

    private float askHours(String prompt) {
        try {
            return Float.parseFloat(ask(prompt).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Нужно число");
        }
    }

    private LocalDate askDate(String prompt) {
        try {
            return LocalDate.parse(ask(prompt + " (ГГГГ-ММ-ДД)"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Дата в формате ГГГГ-ММ-ДД");
        }
    }
}
