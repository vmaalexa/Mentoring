public class Student {
    private final String id;
    private final String name;
    private final String course;
    private final String yearLevel;
    private final String section;

    public Student(String id, String name, String course, String yearLevel, String section) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.yearLevel = yearLevel;
        this.section = section;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public String getYearLevel() { return yearLevel; }
    public String getSection() { return section; }
}
