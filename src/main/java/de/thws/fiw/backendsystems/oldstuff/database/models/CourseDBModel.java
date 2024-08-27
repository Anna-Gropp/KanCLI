package de.thws.fiw.backendsystems.oldstuff.database.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "course")
public class CourseDBModel extends AbstractDBModel {
   private String courseName;
   private int creditPoints;

    public CourseDBModel() {
    }

    public CourseDBModel(String courseName, int creditPoints) {
        this.courseName = courseName;
        this.creditPoints = creditPoints;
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
