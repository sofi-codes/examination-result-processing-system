public class ResultCalculator {

public static int calculateTotal(int[] marks) {
    int total = 0;

    for (int mark : marks) {
        total += mark;
    }

    return total;
}

public static double calculatePercentage(int[] marks) {
    int total = calculateTotal(marks);
    return (total / (marks.length * 100.0)) * 100;
}

public static String calculateGrade(double percentage) {
    if (percentage >= 90) {
        return "O";
    } else if (percentage >= 80) {
        return "A+";
    } else if (percentage >= 70) {
        return "A";
    } else if (percentage >= 60) {
        return "B+";
    } else if (percentage >= 50) {
        return "B";
    } else if (percentage >= 35) {
        return "C";
    } else {
        return "F";
    }
}

public static String calculateResult(int[] marks) {
    for (int mark : marks) {
        if (mark < 35) {
            return "FAIL";
        }
    }

    return "PASS";
}


}
