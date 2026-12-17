import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StudentRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();

    public boolean add(Student student) {
        if (students.containsKey(student.getId())) {
            return false;
        }
        students.put(student.getId(), student);
        return true;
    }

    public boolean update(String originalId, Student student) {
        if (!students.containsKey(originalId)
                || (!originalId.equals(student.getId()) && students.containsKey(student.getId()))) {
            return false;
        }
        if (!originalId.equals(student.getId())) {
            students.remove(originalId);
        }
        students.put(student.getId(), student);
        return true;
    }

    public void delete(String id) {
        students.remove(id);
    }

    public List<Student> find(String query) {
        String term = query.trim().toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();
        for (Student student : students.values()) {
            if (student.getId().toLowerCase(Locale.ROOT).contains(term)
                    || student.getName().toLowerCase(Locale.ROOT).contains(term)) {
                matches.add(student);
            }
        }
        return matches;
    }
}
