import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ResultDAO {

    public Map<Integer, Integer> findMarks(String rollNo) throws SQLException {
        String sql = "SELECT subject_id, marks_obtained FROM results WHERE roll_no = ?";
        Map<Integer, Integer> marks = new HashMap<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, rollNo);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    marks.put(result.getInt(1), result.getInt(2));
                }
            }
        }

        return marks;
    }

    public void saveMarks(String rollNo, Map<Integer, Integer> marks) throws SQLException {
        String sql = "INSERT INTO results (roll_no, subject_id, marks_obtained) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE marks_obtained = VALUES(marks_obtained)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (Map.Entry<Integer, Integer> entry : marks.entrySet()) {
                    statement.setString(1, rollNo);
                    statement.setInt(2, entry.getKey());
                    statement.setInt(3, entry.getValue());
                    statement.addBatch();
                }
                statement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}