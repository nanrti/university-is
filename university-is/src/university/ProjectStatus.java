package university;

/** Состояния научного проекта. */
public enum ProjectStatus {
    PLANNED("запланирован"),
    RUNNING("выполняется"),
    SUSPENDED("приостановлен"),
    FINISHED("завершён"),
    CANCELLED("отменён");

    private final String title;

    ProjectStatus(String title) { this.title = title; }

    public String getTitle() { return title; }
}
