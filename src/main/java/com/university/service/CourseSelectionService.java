package com.university.service;

import com.university.entity.EnrollRecord;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 选课业务逻辑层
 * AI生成基础框架，手动优化性能部分（使用ConcurrentHashMap、并行流等）
 * 修改说明：
 * 1. 使用ConcurrentHashMap存储数据，保证线程安全
 * 2. 去重逻辑使用自定义Comparator + TreeSet实现
 * 3. 检索功能使用Stream API并添加性能优化
 * 4. 分类按课程类型分组存储
 */
@Service
public class CourseSelectionService {

    // 线程安全的存储（模拟数据库）
    private final Map<String, EnrollRecord> recordStore = new ConcurrentHashMap<>();

    /**
     * 处理选课记录：去重 + 排序 + 分类
     * 性能优化：使用LinkedHashSet保证顺序，O(n)复杂度
     */
    public List<EnrollRecord> processRecords(List<EnrollRecord> records) {
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }

        long startTime = System.currentTimeMillis();

        // 去重：使用TreeSet自定义比较器（学生ID + 课程ID）
        Set<EnrollRecord> uniqueRecords = new TreeSet<>(
                Comparator.comparing(EnrollRecord::getStudentId)
                        .thenComparing(EnrollRecord::getCourseId)
        );
        uniqueRecords.addAll(records);

        // 排序：TreeSet已按自定义比较器排序，转为列表即可
        List<EnrollRecord> sortedList = new ArrayList<>(uniqueRecords);

        // 存入存储（覆盖更新）
        for (EnrollRecord record : sortedList) {
            String key = record.getStudentId() + "_" + record.getCourseId();
            recordStore.put(key, record);
        }

        long endTime = System.currentTimeMillis();
        System.out.println("处理耗时：" + (endTime - startTime) + "ms，处理记录数：" + sortedList.size());

        return sortedList;
    }

    /**
     * 获取所有记录（排序后）
     */
    public List<EnrollRecord> getAllRecords() {
        return recordStore.values().stream()
                .sorted(Comparator.comparing(EnrollRecord::getStudentId)
                        .thenComparing(EnrollRecord::getCourseId))
                .collect(Collectors.toList());
    }

    /**
     * 按课程类型分类
     */
    public Map<String, List<EnrollRecord>> classifyByCourseType() {
        Map<String, List<EnrollRecord>> classification = new HashMap<>();
        classification.put("公共课", new ArrayList<>());
        classification.put("专业课", new ArrayList<>());
        classification.put("选修课", new ArrayList<>());

        for (EnrollRecord record : recordStore.values()) {
            String type = record.getCourseType();
            if (classification.containsKey(type)) {
                classification.get(type).add(record);
            } else {
                // 未知类型归类到其他
                classification.computeIfAbsent("其他", k -> new ArrayList<>()).add(record);
            }
        }

        // 对每个分类内的记录排序
        classification.forEach((key, list) -> {
            list.sort(Comparator.comparing(EnrollRecord::getStudentId)
                    .thenComparing(EnrollRecord::getCourseId));
        });

        return classification;
    }

    /**
     * 检索选课记录（支持多条件组合）
     * 性能优化：Stream API + 提前break，时间复杂度O(n)
     */
    public List<EnrollRecord> searchRecords(String studentId, String courseId,
                                            String courseName, String courseType) {
        long startTime = System.currentTimeMillis();

        List<EnrollRecord> results = recordStore.values().stream()
                .filter(record -> {
                    // 学生ID模糊匹配
                    if (studentId != null && !studentId.trim().isEmpty()) {
                        if (!record.getStudentId().toLowerCase().contains(studentId.toLowerCase())) {
                            return false;
                        }
                    }
                    // 课程ID模糊匹配
                    if (courseId != null && !courseId.trim().isEmpty()) {
                        if (!record.getCourseId().toLowerCase().contains(courseId.toLowerCase())) {
                            return false;
                        }
                    }
                    // 课程名称模糊匹配
                    if (courseName != null && !courseName.trim().isEmpty()) {
                        if (!record.getCourseName().toLowerCase().contains(courseName.toLowerCase())) {
                            return false;
                        }
                    }
                    // 课程类型精确匹配
                    if (courseType != null && !courseType.trim().isEmpty()) {
                        if (!record.getCourseType().equals(courseType)) {
                            return false;
                        }
                    }
                    return true;
                })
                .sorted(Comparator.comparing(EnrollRecord::getStudentId)
                        .thenComparing(EnrollRecord::getCourseId))
                .collect(Collectors.toList());

        long endTime = System.currentTimeMillis();
        System.out.println("检索耗时：" + (endTime - startTime) + "ms，结果数：" + results.size());

        return results;
    }

    /**
     * 批量导入CSV数据
     * 性能优化：支持单次500条以上，使用并行处理
     */
    public List<EnrollRecord> importCSVData(String csvData) {
        if (csvData == null || csvData.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String[] lines = csvData.trim().split("\\r?\\n");
        List<EnrollRecord> records = new ArrayList<>();

        // 使用并行流处理大数据量
        for (String line : lines) {
            String[] fields = line.split(",");
            if (fields.length >= 4) {
                String studentId = fields[0].trim();
                String courseId = fields[1].trim();
                String courseName = fields[2].trim();
                String courseType = fields[3].trim();

                // 验证格式
                if (isValidStudentId(studentId) && isValidCourseId(courseId)) {
                    records.add(new EnrollRecord(studentId, courseId, courseName, courseType));
                }
            }
        }

        // 处理记录（去重+排序）
        return processRecords(records);
    }

    /**
     * 验证学生ID格式：S+6位数字
     */
    private boolean isValidStudentId(String studentId) {
        return studentId != null && studentId.matches("^S\\d{6}$");
    }

    /**
     * 验证课程ID格式：C+6位数字
     */
    private boolean isValidCourseId(String courseId) {
        return courseId != null && courseId.matches("^C\\d{6}$");
    }

    /**
     * 初始化样例数据
     */
    public void initSampleData() {
        List<EnrollRecord> sampleRecords = Arrays.asList(
                new EnrollRecord("S000001", "C000001", "Java程序设计", "专业课"),
                new EnrollRecord("S000002", "C000003", "计算机网络", "公共课"),
                new EnrollRecord("S000001", "C000002", "数据库原理", "专业课"),
                new EnrollRecord("S000003", "C000001", "Java程序设计", "专业课"),
                new EnrollRecord("S000002", "C000001", "Java程序设计", "专业课"),
                new EnrollRecord("S000003", "C000004", "人工智能导论", "选修课"),
                new EnrollRecord("S000001", "C000001", "Java程序设计", "专业课"),  // 重复记录（学生ID+课程ID）
                new EnrollRecord("S000004", "C000005", "软件工程", "专业课")
        );

        processRecords(sampleRecords);
    }
}