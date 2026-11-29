public class Subject {

    public final int id;
    public final String code;
    public final String name;
    public final String type;
    public final int maxMarks;

    public Subject(int id, String code, String name, String type, int maxMarks) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.maxMarks = maxMarks;
    }
}