package university;

import java.time.LocalDate;

/** Проверки бизнес-правил без внешних библиотек. */
public class UniversityTest {
    private static int passed;

    private static void ok(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
        System.out.println("OK " + (++passed) + ". " + what);
    }

    private static void fails(Runnable action, String what) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            ok(true, what);
            return;
        }
        throw new AssertionError("Ожидалась ошибка: " + what);
    }

    public static void main(String[] args) {
        University u = new University("Тест");
        int before = Employee.getCounter();
        u.hireAdministrative(1, "А", "a@x.ru");
        fails(() -> u.hireAdministrative(1, "Б", "b@x.ru"), "социальный код уникален");
        fails(() -> u.hireAdministrative(2, "Б", "без-собаки"), "неверный e-mail отклоняется");
        u.createFaculty("Ф", 1, "К1", "адрес");
        fails(() -> u.createFaculty("Ф2", 1, "К9", "адрес"), "декан руководит не более чем одним факультетом");
        u.addInstitute("Ф", "К2", "адрес");
        ok(u.findViolations().size() == 2, "пустые кафедры отмечаются");
        fails(() -> u.hireAssociate(3, "В", "v@x.ru", "ИИ", "нет"), "сотрудник без кафедры не принимается");
        u.hireAssociate(3, "В", "v@x.ru", "ИИ", "К1");
        u.hireLecturer(4, "Г", "g@x.ru", "БД", "К2");
        u.attachToInstitute(3, "К2");
        fails(() -> u.attachToInstitute(3, "К2"), "повторное прикрепление запрещено");
        ok(u.getNumberOfEmployees() == 3 && Employee.getCounter() - before == 3, "число сотрудников учитывается");

        LocalDate day = LocalDate.of(2026, 1, 1);
        fails(() -> u.createProject("П", day, day.minusDays(1), 3, 10), "окончание раньше начала");
        fails(() -> u.createProject("П", day, day, 1, 10), "администратор не участвует в проектах");
        u.createProject("П", day, day.plusDays(100), 3, 10);
        fails(() -> u.addParticipation("П", 3, 5), "повторное участие запрещено");
        fails(() -> u.addParticipation("П", 4, 0), "часы участия положительны");
        fails(() -> u.changeProjectStatus("П", 4), "нельзя завершить не начатый проект");
        ok(u.changeProjectStatus("П", 1).equals("выполняется"), "проект начат");
        u.changeProjectStatus("П", 2);
        fails(() -> u.addParticipation("П", 4, 5), "в приостановленный проект не добавляют");
        u.changeProjectStatus("П", 3);
        u.addParticipation("П", 4, 5);
        ok(u.changeProjectStatus("П", 4).equals("завершён"), "проект завершён");
        fails(() -> u.changeProjectStatus("П", 5), "завершённый проект не отменить");

        fails(() -> u.createCourse(1, "К", 4, 3), "курс ведёт только преподаватель");
        u.createCourse(1, "Курс 1", 10, 4);
        u.createCourse(2, "Курс 2", 8, 4);
        ok(true, "нагрузка ровно 18 часов допустима");
        fails(() -> u.createCourse(3, "Курс 3", 1, 4), "превышение нагрузки запрещено");
        fails(() -> u.assignLecturer(1, 4), "повторное назначение запрещено");
        fails(() -> u.createCourse(1, "Другой", 2, 4), "номер курса уникален");
        u.hireLecturer(5, "Д", "d@x.ru", "Сети", "К1");
        u.assignLecturer(1, 5);
        ok(u.getReport().contains("Курс 1") && u.findViolations().isEmpty(), "отчёт формируется, кратности выполнены");
        System.out.println("Пройдено проверок: " + passed);
    }
}
