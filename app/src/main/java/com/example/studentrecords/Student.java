
package com.example.studentrecords;

// A plain Java object (POJO) that Firestore can convert
// to and from a document.

public class Student {

    private String regNo;
    private String name;
    private String course;
    private int year;

    // Required no-argument constructor for Firestore
    public Student() {
    }

    // Constructor
    public Student(String regNo, String name, String course, int year) {
        this.regNo = regNo;
        this.name = name;
        this.course = course;
        this.year = year;
    }

    // Getters and setters
    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }
}
