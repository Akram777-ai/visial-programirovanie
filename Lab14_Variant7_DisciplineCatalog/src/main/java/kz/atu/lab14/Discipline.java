package kz.atu.lab14;

public class Discipline {
    private final int id;
    private String name;
    private String code;
    private int credits;
    private String semester;

    public Discipline(int id, String name, String code, int credits, String semester) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.semester = semester;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public int getCredits() { return credits; }
    public String getSemester() { return semester; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }
    public void setCredits(int credits) { this.credits = credits; }
    public void setSemester(String semester) { this.semester = semester; }
}
