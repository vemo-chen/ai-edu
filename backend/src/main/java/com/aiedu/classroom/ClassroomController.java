package com.aiedu.classroom;

import com.aiedu.admin.AdminManagementService;
import com.aiedu.admin.ClassCommand;
import com.aiedu.common.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/classes")
public class ClassroomController {
    private final ClassroomService classroomService;
    private final AdminManagementService adminManagementService;

    public ClassroomController(ClassroomService classroomService, AdminManagementService adminManagementService) {
        this.classroomService = classroomService;
        this.adminManagementService = adminManagementService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listClasses() {
        return ApiResponse.ok(adminManagementService.listClasses());
    }

    @GetMapping("/{classId}")
    public ApiResponse<Map<String, Object>> getClassDetail(@PathVariable Long classId) {
        return ApiResponse.ok(classroomService.getClassDetail(classId));
    }

    @PostMapping
    public ApiResponse<Map<String, Long>> createClass(@RequestBody ClassCommand request) {
        return ApiResponse.ok(Map.of("classId", adminManagementService.createClass(request)));
    }

    @PutMapping("/{classId}")
    public ApiResponse<Void> updateClass(@PathVariable Long classId, @RequestBody ClassCommand request) {
        adminManagementService.updateClass(classId, request);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{classId}")
    public ApiResponse<Void> deleteClass(@PathVariable Long classId) {
        adminManagementService.deleteClass(classId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{classId}/teachers")
    public ApiResponse<Void> assignTeacher(
            @PathVariable Long classId,
            @RequestBody AssignTeacherRequest request
    ) {
        classroomService.assignTeacherToClass(classId, request.teacherId(), request.headTeacher());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{classId}/students")
    public ApiResponse<Void> assignStudent(
            @PathVariable Long classId,
            @RequestBody AssignStudentRequest request
    ) {
        classroomService.assignStudentToClass(classId, request.studentId());
        return ApiResponse.ok(null);
    }

    @PostMapping("/{classId}/seat-layout")
    public ApiResponse<Map<String, Long>> createSeatLayout(
            @PathVariable Long classId,
            @RequestBody SeatLayoutRequest request
    ) {
        Long layoutId = classroomService.createSeatLayout(classId, request.rowsCount(), request.columnsCount());
        return ApiResponse.ok(Map.of("layoutId", layoutId));
    }

    @PutMapping("/{classId}/seats")
    public ApiResponse<Void> assignSeat(
            @PathVariable Long classId,
            @RequestBody AssignSeatRequest request
    ) {
        classroomService.assignSeat(classId, request.studentId(), request.seatRow(), request.seatColumn());
        return ApiResponse.ok(null);
    }

    public record AssignTeacherRequest(Long teacherId, boolean headTeacher) {
    }

    public record AssignStudentRequest(Long studentId) {
    }

    public record SeatLayoutRequest(int rowsCount, int columnsCount) {
    }

    public record AssignSeatRequest(Long studentId, int seatRow, int seatColumn) {
    }
}
