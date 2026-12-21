package university;

import java.util.LinkedHashSet;
import java.util.Set;

/** Преподаватель: научный сотрудник, который ведёт курсы. */
public class Lecturer extends ResearchAssociate {
    public static final float MAX_WEEKLY_LOAD = 18f;

    private final Set<Course> courses = new LinkedHashSet<>();

    public Lecturer(int ssNo, String name, String email, String fieldOfStudy, Institute institute) {
        super(ssNo, name, email, fieldOfStudy, institute);
    }

    public float getWeeklyLoad() {
        float load = 0;
        for (Course course : courses) load += course.getHours();
        return load;
    }

    /** Проверяет, можно ли назначить курс; иначе бросает исключение с причиной. */
    void checkCanTeach(Course course) {
        if (courses.contains(course))
            throw new IllegalArgumentException("Преподаватель уже ведёт этот курс");
        if (getWeeklyLoad() + course.getHours() > MAX_WEEKLY_LOAD)
            throw new IllegalArgumentException("Превышена нагрузка " + MAX_WEEKLY_LOAD + " ч/нед.");
    }

    void addCourse(Course course) { courses.add(course); }

    public Set<Course> getCourses() { return Set.copyOf(courses); }

    @Override
    public String getPosition() { return "преподаватель"; }
}
