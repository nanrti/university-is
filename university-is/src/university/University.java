package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Университетская информационная система: все операции прецедентов. */
public class University {
    private final String name;
    private final Map<Integer, Employee> employees = new LinkedHashMap<>();
    private final Map<String, Faculty> faculties = new LinkedHashMap<>();
    private final Map<String, Institute> institutes = new LinkedHashMap<>();
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();

    public University(String name) {
        this.name = Check.text(name, "название университета");
    }

    // ---------- UC01: приём сотрудников ----------
    public void hireAdministrative(int ssNo, String fullName, String email) {
        checkFreeNumber(ssNo);
        register(new AdministrativeEmployee(ssNo, fullName, email));
    }

    public void hireAssociate(int ssNo, String fullName, String email, String field, String instituteName) {
        checkFreeNumber(ssNo);
        Institute institute = findInstitute(instituteName);
        ResearchAssociate associate = new ResearchAssociate(ssNo, fullName, email, field, institute);
        institute.addAssociate(associate);
        register(associate);
    }

    public void hireLecturer(int ssNo, String fullName, String email, String field, String instituteName) {
        checkFreeNumber(ssNo);
        Institute institute = findInstitute(instituteName);
        Lecturer lecturer = new Lecturer(ssNo, fullName, email, field, institute);
        institute.addAssociate(lecturer);
        register(lecturer);
    }

    // ---------- UC02–UC05: структура университета ----------
    public void createFaculty(String facultyName, int deanSsNo, String instituteName, String address) {
        String key = Check.text(facultyName, "название факультета");
        if (faculties.containsKey(key)) throw new IllegalArgumentException("Такой факультет уже есть");
        checkFreeInstitute(instituteName);
        Faculty faculty = new Faculty(key, findFreeDean(deanSsNo));
        Institute institute = faculty.createInstitute(instituteName, address);
        faculties.put(key, faculty);
        institutes.put(institute.getName(), institute);
    }

    public void addInstitute(String facultyName, String instituteName, String address) {
        Faculty faculty = findFaculty(facultyName);
        checkFreeInstitute(instituteName);
        Institute institute = faculty.createInstitute(instituteName, address);
        institutes.put(institute.getName(), institute);
    }

    public void appointDean(String facultyName, int ssNo) {
        Faculty faculty = findFaculty(facultyName);
        faculty.setDean(findFreeDean(ssNo));
    }

    public void attachToInstitute(int ssNo, String instituteName) {
        findAssociate(ssNo).addInstitute(findInstitute(instituteName));
    }

    // ---------- UC06–UC08: научные проекты ----------
    public void createProject(String projectName, LocalDate start, LocalDate end, int ssNo, int hours) {
        String key = Check.text(projectName, "название проекта");
        if (projects.containsKey(key)) throw new IllegalArgumentException("Такой проект уже есть");
        ResearchAssociate first = findAssociate(ssNo);
        if (hours <= 0) throw new IllegalArgumentException("Количество часов должно быть положительным");
        Project project = new Project(key, start, end);
        project.addParticipant(first, hours);
        projects.put(key, project);
    }

    public void addParticipation(String projectName, int ssNo, int hours) {
        Project project = findProject(projectName);
        ResearchAssociate associate = findAssociate(ssNo);
        project.addParticipant(associate, hours);
    }

    /** action: 1 начать, 2 приостановить, 3 возобновить, 4 завершить, 5 отменить. */
    public String changeProjectStatus(String projectName, int action) {
        Project project = findProject(projectName);
        switch (action) {
            case 1 -> project.start();
            case 2 -> project.suspend();
            case 3 -> project.resume();
            case 4 -> project.finish();
            case 5 -> project.cancel();
            default -> throw new IllegalArgumentException("Действие от 1 до 5");
        }
        return project.getStatus().getTitle();
    }

    // ---------- UC09–UC10: курсы ----------
    public void createCourse(int id, String courseName, float hours, int lecturerSsNo) {
        if (courses.containsKey(id)) throw new IllegalArgumentException("Номер курса уже занят");
        Lecturer lecturer = findLecturer(lecturerSsNo);
        Course course = new Course(id, courseName, hours);
        course.addLecturer(lecturer);
        courses.put(id, course);
    }

    public void assignLecturer(int courseId, int ssNo) {
        Course course = findCourse(courseId);
        Lecturer lecturer = findLecturer(ssNo);
        course.addLecturer(lecturer);
    }

    // ---------- UC11: сведения об университете ----------
    public String getReport() {
        StringBuilder out = new StringBuilder();
        out.append("=== ").append(name).append(" ===\n");
        out.append("Число сотрудников: ").append(getNumberOfEmployees()).append('\n');
        for (Faculty f : faculties.values()) {
            out.append("Факультет ").append(f.getName())
               .append(" (декан: ").append(f.getDean().getName()).append(")\n");
            for (Institute i : f.getInstitutes())
                out.append("   Кафедра ").append(i.getName()).append(", ").append(i.getAddress()).append('\n');
        }
        out.append("Сотрудники:\n");
        for (Employee e : employees.values()) {
            out.append("   ").append(e.getSsNo()).append("  ").append(e.getName())
               .append(", ").append(e.getPosition()).append(", ").append(e.getEmail());
            if (e instanceof ResearchAssociate r) {
                out.append("\n        область: ").append(r.getFieldOfStudy()).append("; кафедры: ")
                   .append(String.join(", ", r.getInstitutes().stream().map(Institute::getName).sorted().toList()));
            }
            if (e instanceof Lecturer l)
                out.append("; нагрузка: ").append(l.getWeeklyLoad()).append(" ч/нед.");
            out.append('\n');
        }
        out.append("Проекты:\n");
        for (Project p : projects.values()) {
            out.append("   ").append(p.getName()).append(" [").append(p.getStatus().getTitle()).append("] ")
               .append(p.getStart()).append(" .. ").append(p.getEnd())
               .append(", всего ").append(p.getTotalHours()).append(" ч\n");
            for (Participation part : p.getParticipations())
                out.append("        ").append(part.getAssociate().getName())
                   .append(": ").append(part.getHours()).append(" ч\n");
        }
        out.append("Курсы:\n");
        for (Course c : courses.values()) {
            out.append("   ").append(c.getId()).append("  ").append(c.getName())
               .append(", ").append(c.getHours()).append(" ч/нед.; ведут: ")
               .append(String.join(", ", c.getLecturers().stream().map(Employee::getName).sorted().toList()))
               .append('\n');
        }
        for (String warning : findViolations()) out.append("Внимание: ").append(warning).append('\n');
        return out.toString();
    }

    /** Кратности «1..*», которые временно могут быть не выполнены сразу после создания объекта. */
    public List<String> findViolations() {
        List<String> result = new ArrayList<>();
        for (Institute i : institutes.values())
            if (i.getAssociates().isEmpty()) result.add("на кафедре " + i.getName() + " нет научных сотрудников");
        for (Employee e : employees.values())
            if (e instanceof Lecturer l && l.getCourses().isEmpty())
                result.add("у преподавателя " + l.getName() + " нет курсов");
        return result;
    }

    public int getNumberOfEmployees() { return employees.size(); }

    public boolean isEmpty() { return employees.isEmpty(); }

    // ---------- поиск и проверки ----------
    private void register(Employee employee) {
        employees.put(employee.getSsNo(), employee);
        Employee.countHired();
    }

    private void checkFreeNumber(int ssNo) {
        if (employees.containsKey(ssNo)) throw new IllegalArgumentException("Социальный код уже занят");
    }

    private void checkFreeInstitute(String instituteName) {
        if (institutes.containsKey(Check.text(instituteName, "название кафедры")))
            throw new IllegalArgumentException("Такая кафедра уже есть");
    }

    private Employee findEmployee(int ssNo) {
        Employee e = employees.get(ssNo);
        if (e == null) throw new IllegalArgumentException("Нет сотрудника с кодом " + ssNo);
        return e;
    }

    private Employee findFreeDean(int ssNo) {
        Employee e = findEmployee(ssNo);
        for (Faculty f : faculties.values())
            if (f.getDean() == e) throw new IllegalArgumentException("Сотрудник уже декан факультета " + f.getName());
        return e;
    }

    private ResearchAssociate findAssociate(int ssNo) {
        if (findEmployee(ssNo) instanceof ResearchAssociate r) return r;
        throw new IllegalArgumentException("Нужен научный сотрудник");
    }

    private Lecturer findLecturer(int ssNo) {
        if (findEmployee(ssNo) instanceof Lecturer l) return l;
        throw new IllegalArgumentException("Вести курсы может только преподаватель");
    }

    private Faculty findFaculty(String facultyName) {
        Faculty f = faculties.get(Check.text(facultyName, "название факультета"));
        if (f == null) throw new IllegalArgumentException("Нет факультета " + facultyName);
        return f;
    }

    private Institute findInstitute(String instituteName) {
        Institute i = institutes.get(Check.text(instituteName, "название кафедры"));
        if (i == null) throw new IllegalArgumentException("Нет кафедры " + instituteName);
        return i;
    }

    private Project findProject(String projectName) {
        Project p = projects.get(Check.text(projectName, "название проекта"));
        if (p == null) throw new IllegalArgumentException("Нет проекта " + projectName);
        return p;
    }

    private Course findCourse(int id) {
        Course c = courses.get(id);
        if (c == null) throw new IllegalArgumentException("Нет курса с номером " + id);
        return c;
    }
}
