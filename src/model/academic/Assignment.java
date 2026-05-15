package model.academic;
import java.io.Serializable;

public class Assignment implements Serializable{

    private String assignmentID;
    private String title;
    private String description;
    private String deadline;
    private int totalMarks;
    private int obtainedMarks;

    public Assignment(String assignmentID, String title, String description,
                      String deadline, int totalMarks) {
        this.assignmentID = assignmentID;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.totalMarks = totalMarks;
        this.obtainedMarks = 0;
    }

    public void gradeAssignment(int marks) {
        if (marks < 0 || marks > totalMarks)
            throw new IllegalArgumentException("Marks out of range: " + marks);
        this.obtainedMarks = marks;
    }

    public String getAssignmentID() { return assignmentID; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public String getDeadline() { return deadline; }

    public int getTotalMarks() { return totalMarks; }

    public int getObtainedMarks() { return obtainedMarks; }

    public String toString() {
        return assignmentID + " | " + title +
                " | Marks: " + obtainedMarks + "/" + totalMarks;
    }
}