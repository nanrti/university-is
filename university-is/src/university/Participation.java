package university;

/** Участие сотрудника в проекте (класс ассоциации). */
public class Participation {
    private final ResearchAssociate associate;
    private final Project project;
    private final int hours;

    Participation(ResearchAssociate associate, Project project, int hours) {
        if (hours <= 0) throw new IllegalArgumentException("Количество часов должно быть положительным");
        this.associate = associate;
        this.project = project;
        this.hours = hours;
    }

    public ResearchAssociate getAssociate() { return associate; }
    public Project getProject() { return project; }
    public int getHours() { return hours; }
}
