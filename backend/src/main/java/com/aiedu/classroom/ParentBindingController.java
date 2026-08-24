package com.aiedu.classroom;

import com.aiedu.common.ApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class ParentBindingController {
    private final ClassroomService classroomService;

    public ParentBindingController(ClassroomService classroomService) {
        this.classroomService = classroomService;
    }

    @PostMapping("/{studentId}/parent-bindings")
    public ApiResponse<Void> bindParent(
            @PathVariable Long studentId,
            @RequestBody ParentBindingRequest request
    ) {
        classroomService.bindParentToStudent(request.parentId(), studentId, request.bindCode());
        return ApiResponse.ok(null);
    }

    public record ParentBindingRequest(Long parentId, String bindCode) {
    }
}
