package com.university.entity;

/**
 * 选课记录实体类
 * 修改说明：增加了courseType字段，用于支持课程分类功能
 * 修改原因：第一题只有学生ID、课程ID、课程名称，需要扩展支持课程类型分类存储
 */
public class EnrollRecord {
    private String studentId;
    private String courseId;
    private String courseName;
    private String courseType;  // 新增：课程类型（公共课/专业课/选修课）

    public EnrollRecord() {}

    public EnrollRecord(String studentId, String courseId, String courseName, String courseType) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseType = courseType;
    }

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }

    @Override
    public String toString() {
        return String.format("学生ID：%s，课程ID：%s，课程名称：%s，课程类型：%s",
                studentId, courseId, courseName, courseType);
    }
}