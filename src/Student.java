import java.time.LocalDate;

public class Student {

private String rollNo;
private String name;
private LocalDate birthDate;

public Student(String rollNo, String name, LocalDate birthDate) {
    this.rollNo = rollNo;
    this.name = name;
    this.birthDate = birthDate;
}

public String getRollNo() {
    return rollNo;
}

public String getName() {
    return name;
}

public LocalDate getBirthDate() {
    return birthDate;
}


}
