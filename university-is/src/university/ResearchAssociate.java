package university;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Научный сотрудник. Прикреплён минимум к одной кафедре. */
public class ResearchAssociate extends Employee {
    private final String fieldOfStudy;
    private final Set<Institute> institutes = new LinkedHashSet<>();
    private final List<Participation> participations = new ArrayList<>();

    public ResearchAssociate(int ssNo, String name, String email, String fieldOfStudy, Institute institute) {
        super(ssNo, name, email);
        this.fieldOfStudy = Check.text(fieldOfStudy, "область исследований");
        if (institute == null) throw new IllegalArgumentException("Нужна хотя бы одна кафедра");
        this.institutes.add(institute);
    }

    void addInstitute(Institute institute) {
        if (!institutes.add(institute))
            throw new IllegalArgumentException("Сотрудник уже прикреплён к этой кафедре");
        institute.addAssociate(this);
    }

    void addParticipation(Participation participation) { participations.add(participation); }

    public String getFieldOfStudy() { return fieldOfStudy; }
    public Set<Institute> getInstitutes() { return Set.copyOf(institutes); }
    public List<Participation> getParticipations() { return List.copyOf(participations); }

    @Override
    public String getPosition() { return "научный сотрудник"; }
}
