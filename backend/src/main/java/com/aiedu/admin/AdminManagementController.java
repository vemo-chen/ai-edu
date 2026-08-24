package com.aiedu.admin;

import com.aiedu.common.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminManagementController {
    private final AdminManagementService adminManagementService;

    public AdminManagementController(AdminManagementService adminManagementService) {
        this.adminManagementService = adminManagementService;
    }

    @GetMapping("/students")
    public ApiResponse<List<Map<String, Object>>> listStudents(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(adminManagementService.listStudents(schoolId));
    }

    @GetMapping("/students/{studentId}")
    public ApiResponse<Map<String, Object>> getStudent(@PathVariable Long studentId) {
        return ApiResponse.ok(adminManagementService.getStudent(studentId));
    }

    @PostMapping("/students")
    public ApiResponse<Map<String, Long>> createStudent(@RequestBody StudentCommand command) {
        return ApiResponse.ok(Map.of("studentId", adminManagementService.createStudent(command)));
    }

    @PutMapping("/students/{studentId}")
    public ApiResponse<Void> updateStudent(@PathVariable Long studentId, @RequestBody StudentCommand command) {
        adminManagementService.updateStudent(studentId, command);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/students/{studentId}")
    public ApiResponse<Void> deleteStudent(@PathVariable Long studentId) {
        adminManagementService.deleteStudent(studentId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/teachers")
    public ApiResponse<List<Map<String, Object>>> listTeachers(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(adminManagementService.listTeachers(schoolId));
    }

    @GetMapping("/teachers/{teacherId}")
    public ApiResponse<Map<String, Object>> getTeacher(@PathVariable Long teacherId) {
        return ApiResponse.ok(adminManagementService.getTeacher(teacherId));
    }

    @PostMapping("/teachers")
    public ApiResponse<Map<String, Long>> createTeacher(@RequestBody TeacherCommand command) {
        return ApiResponse.ok(Map.of("teacherId", adminManagementService.createTeacher(command)));
    }

    @PutMapping("/teachers/{teacherId}")
    public ApiResponse<Void> updateTeacher(@PathVariable Long teacherId, @RequestBody TeacherCommand command) {
        adminManagementService.updateTeacher(teacherId, command);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/teachers/{teacherId}")
    public ApiResponse<Void> deleteTeacher(@PathVariable Long teacherId) {
        adminManagementService.deleteTeacher(teacherId);
        return ApiResponse.ok(null);
    }
}
