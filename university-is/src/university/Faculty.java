package university;

import java.util.ArrayList;
import java.util.List;

/** Факультет. Кафедры входят в его состав (композиция). */
public class Faculty {
    private final String name;
    private Employee dean;
    private final List<Institute> institutes = new ArrayList<>();

    Faculty(String name, Employee dean) {
        this.name = Check.text(name, "название факультета");
        this.dean = dean;
    }

    Institute createInstitute(String instituteName, String address) {
        Institute institute = new Institute(instituteName, address, this);
        institutes.add(institute);
        return institute;
    }

    void setDean(Employee dean) { this.dean = dean; }

    public String getName() { return name; }
    public Employee getDean() { return dean; }
    public List<Institute> getInstitutes() { return List.copyOf(institutes); }
}
