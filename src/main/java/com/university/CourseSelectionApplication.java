package com.university;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CourseSelectionApplication {
    public static void main(String[] args) {
        SpringApplication.run(CourseSelectionApplication.class, args);
        System.out.println("=== 高校选课管理系统启动成功 ===");
        System.out.println("访问地址：http://localhost:8080");
    }
}