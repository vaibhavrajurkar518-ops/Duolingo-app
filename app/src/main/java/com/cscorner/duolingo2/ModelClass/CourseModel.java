package com.cscorner.duolingo2.ModelClass;

public class CourseModel {

    private int courseId;
    private int courseImage; // drawable resource id
    private String courseName;
    private String courseFees;
    private String courseDescription; // NEW FIELD

    // Constructor
    public CourseModel(int courseId, int courseImage, String courseName, String courseFees, String courseDescription) {
        this.courseId = courseId;
        this.courseImage = courseImage;
        this.courseName = courseName;
        this.courseFees = courseFees;
        this.courseDescription = courseDescription;
    }

    public int getCourseId() {
        return courseId;
    }

    public int getCourseImage() {
        return courseImage;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseFees() {
        return courseFees;
    }

    public String getCourseDescription() {
        return courseDescription;
    }


    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public void setCourseImage(int courseImage) {
        this.courseImage = courseImage;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public void setCourseFees(String courseFees) {
        this.courseFees = courseFees;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }
}
