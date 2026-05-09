package com.university.controller;

import com.university.entity.EnrollRecord;
import com.university.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 选课管理Controller
 * AI生成基础代码，手动优化部分：
 * 1. 添加了异常处理机制
 * 2. 统一返回格式
 * 3. 完善参数校验
 */
@Controller
public class CourseSelectionController {

    @Autowired
    private CourseSelectionService courseSelectionService;

    /**
     * 首页（Thymeleaf渲染）
     */
    @GetMapping("/")
    public String index(Model model) {
        // 初始化样例数据
        courseSelectionService.initSampleData();

        List<EnrollRecord> allRecords = courseSelectionService.getAllRecords();
        Map<String, List<EnrollRecord>> classifiedRecords = courseSelectionService.classifyByCourseType();

        model.addAttribute("records", allRecords);
        model.addAttribute("classifiedRecords", classifiedRecords);
        model.addAttribute("totalCount", allRecords.size());

        return "index";
    }

    /**
     * API: 获取所有选课记录
     */
    @GetMapping("/api/records")
    @ResponseBody
    public Map<String, Object> getAllRecords() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<EnrollRecord> records = courseSelectionService.getAllRecords();
            response.put("success", true);
            response.put("data", records);
            response.put("total", records.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取数据失败：" + e.getMessage());
        }
        return response;
    }

    /**
     * API: 按课程类型获取分类数据
     */
    @GetMapping("/api/classified")
    @ResponseBody
    public Map<String, Object> getClassifiedRecords() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, List<EnrollRecord>> classified = courseSelectionService.classifyByCourseType();
            response.put("success", true);
            response.put("data", classified);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取分类数据失败：" + e.getMessage());
        }
        return response;
    }

    /**
     * API: 批量导入CSV数据
     */
    @PostMapping("/api/import")
    @ResponseBody
    public Map<String, Object> importCSV(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String csvData = request.get("csvData");
            if (csvData == null || csvData.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "CSV数据不能为空");
                return response;
            }

            List<EnrollRecord> processedRecords = courseSelectionService.importCSVData(csvData);
            Map<String, List<EnrollRecord>> classified = courseSelectionService.classifyByCourseType();

            response.put("success", true);
            response.put("message", "成功导入 " + processedRecords.size() + " 条选课记录（去重后）");
            response.put("data", processedRecords);
            response.put("classified", classified);
            response.put("total", processedRecords.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "导入失败：" + e.getMessage());
        }
        return response;
    }

    /**
     * API: 检索选课记录
     */
    @GetMapping("/api/search")
    @ResponseBody
    public Map<String, Object> searchRecords(
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String courseId,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) String courseType) {

        Map<String, Object> response = new HashMap<>();
        try {
            List<EnrollRecord> results = courseSelectionService.searchRecords(
                    studentId, courseId, courseName, courseType
            );

            if (results.isEmpty()) {
                response.put("success", false);
                response.put("message", "无匹配选课记录");
                response.put("data", results);
            } else {
                response.put("success", true);
                response.put("message", "找到 " + results.size() + " 条匹配记录");
                response.put("data", results);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "检索失败：" + e.getMessage());
        }
        return response;
    }
}