package university;

import java.util.LinkedHashSet;
import java.util.Set;

/** Учебный курс. */
public class Course {
    private final int id;
    private final String name;
    private final float hours;   // часов в неделю
    private final Set<Lecturer> lecturers = new LinkedHashSet<>();

    Course(int id, String name, float hours) {
        if (id <= 0) throw new IllegalArgumentException("Номер курса должен быть положительным");
        if (!(hours > 0 && hours <= Lecturer.MAX_WEEKLY_LOAD))
            throw new IllegalArgumentException("Часы в неделю: больше 0 и не более " + Lecturer.MAX_WEEKLY_LOAD);
        this.id = id;
        this.name = Check.text(name, "название курса");
        this.hours = hours;
    }

    void addLecturer(Lecturer lecturer) {
        lecturer.checkCanTeach(this);
        lecturers.add(lecturer);
        lecturer.addCourse(this);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public float getHours() { return hours; }
    public Set<Lecturer> getLecturers() { return Set.copyOf(lecturers); }
}
