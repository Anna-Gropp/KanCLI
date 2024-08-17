package de.thws.fiw.backendsystems.api.models;

public class CourseModel extends AbstractModel {
    private String courseName;
    private int creditPoints;

    public CourseModel() {
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getCreditPoints() {
        return creditPoints;
    }

    public void setCreditPoints(int creditPoints) {
        this.creditPoints = creditPoints;
    }
}
