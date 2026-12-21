package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Научный проект. */
public class Project {
    private final String name;
    private final LocalDate start;
    private final LocalDate end;
    private ProjectStatus status = ProjectStatus.PLANNED;
    private final List<Participation> participations = new ArrayList<>();

    Project(String name, LocalDate start, LocalDate end) {
        this.name = Check.text(name, "название проекта");
        if (start == null || end == null || end.isBefore(start))
            throw new IllegalArgumentException("Дата окончания не может быть раньше даты начала");
        this.start = start;
        this.end = end;
    }

    Participation addParticipant(ResearchAssociate associate, int hours) {
        if (status != ProjectStatus.PLANNED && status != ProjectStatus.RUNNING)
            throw new IllegalArgumentException("Нельзя добавить участника: проект " + status.getTitle());
        for (Participation p : participations) {
            if (p.getAssociate() == associate)
                throw new IllegalArgumentException("Сотрудник уже участвует в проекте");
        }
        Participation participation = new Participation(associate, this, hours);
        participations.add(participation);
        associate.addParticipation(participation);
        return participation;
    }

    void start()   { changeStatus(ProjectStatus.RUNNING, ProjectStatus.PLANNED); }
    void suspend() { changeStatus(ProjectStatus.SUSPENDED, ProjectStatus.RUNNING); }
    void resume()  { changeStatus(ProjectStatus.RUNNING, ProjectStatus.SUSPENDED); }
    void finish()  { changeStatus(ProjectStatus.FINISHED, ProjectStatus.RUNNING); }
    void cancel()  {
        changeStatus(ProjectStatus.CANCELLED,
                ProjectStatus.PLANNED, ProjectStatus.RUNNING, ProjectStatus.SUSPENDED);
    }

    private void changeStatus(ProjectStatus target, ProjectStatus... allowed) {
        for (ProjectStatus from : allowed) {
            if (status == from) {
                status = target;
                return;
            }
        }
        throw new IllegalArgumentException("Переход невозможен: проект " + status.getTitle());
    }

    public int getTotalHours() {
        int total = 0;
        for (Participation p : participations) total += p.getHours();
        return total;
    }

    public String getName() { return name; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }
    public ProjectStatus getStatus() { return status; }
    public List<Participation> getParticipations() { return List.copyOf(participations); }
}
