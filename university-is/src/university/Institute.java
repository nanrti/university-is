package university;

import java.util.LinkedHashSet;
import java.util.Set;

/** Кафедра факультета. */
public class Institute {
    private final String name;
    private final String address;
    private final Faculty faculty;
    private final Set<ResearchAssociate> associates = new LinkedHashSet<>();

    Institute(String name, String address, Faculty faculty) {
        this.name = Check.text(name, "название кафедры");
        this.address = Check.text(address, "адрес");
        this.faculty = faculty;
    }

    void addAssociate(ResearchAssociate associate) { associates.add(associate); }

    public String getName() { return name; }
    public String getAddress() { return address; }
    public Faculty getFaculty() { return faculty; }
    public Set<ResearchAssociate> getAssociates() { return Set.copyOf(associates); }
}
