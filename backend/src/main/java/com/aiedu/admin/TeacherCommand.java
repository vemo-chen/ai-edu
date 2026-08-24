package com.aiedu.admin;

public record TeacherCommand(Long schoolId, String name, String phone, String username, String password) {
}
