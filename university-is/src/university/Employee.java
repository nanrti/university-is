package university;

/** Сотрудник университета. */
public abstract class Employee {
    private static int counter;   // общее число принятых сотрудников

    private final int ssNo;
    private final String name;
    private final String email;

    protected Employee(int ssNo, String name, String email) {
        if (ssNo <= 0) throw new IllegalArgumentException("Социальный код должен быть положительным числом");
        this.ssNo = ssNo;
        this.name = Check.text(name, "имя");
        this.email = Check.email(email);
    }

    static void countHired() { counter++; }

    public static int getCounter() { return counter; }
    public int getSsNo() { return ssNo; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public abstract String getPosition();
}
