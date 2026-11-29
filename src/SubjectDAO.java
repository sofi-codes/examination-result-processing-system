import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
 
public class SubjectDAO {
 
    public List<Subject> findAll() throws SQLException {
        String sql = "SELECT subject_id, subject_code, subject_name, subject_type, max_marks FROM subjects ORDER BY subject_id";
        List<Subject> subjects = new ArrayList<>();
 
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
 
            while (result.next()) {
                subjects.add(new Subject(result.getInt(1), result.getString(2),
                        result.getString(3), result.getString(4), result.getInt(5)));
            }
        }
 
        return subjects;
    }
}