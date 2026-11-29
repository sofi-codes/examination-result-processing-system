import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

public class StudentDAO {

public boolean saveStudent(Student student) {
    String sql = "INSERT INTO students (roll_no, name, birth_date) VALUES (?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE name = VALUES(name), birth_date = VALUES(birth_date)";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, student.getRollNo());
        statement.setString(2, student.getName());
        statement.setDate(3, Date.valueOf(student.getBirthDate()));

        statement.executeUpdate();
        return true;

    } catch (SQLException e) {
        System.out.println("Error saving student: " + e.getMessage());
        return false;
    }
}

public Student findStudent(String rollNo) {
    String sql = "SELECT * FROM students WHERE roll_no = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, rollNo);

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                String name = result.getString("name");
                LocalDate birthDate = result.getDate("birth_date").toLocalDate();

                return new Student(rollNo, name, birthDate);
            }
        }

    } catch (SQLException e) {
        System.out.println("Error finding student: " + e.getMessage());
    }

    return null;
}


public boolean updateStudent(Student student) {
    String sql = "UPDATE students SET name = ?, birth_date = ? WHERE roll_no = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, student.getName());
        statement.setDate(2, Date.valueOf(student.getBirthDate()));
        statement.setString(3, student.getRollNo());

        int rowsUpdated = statement.executeUpdate();

        return rowsUpdated > 0;

    } catch (SQLException e) {
        System.out.println("Error updating student: " + e.getMessage());
        return false;
    }
}

}
