package com.aiedu.classroom;

import com.aiedu.common.BusinessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClassroomService {
    private final JdbcTemplate jdbcTemplate;

    public ClassroomService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> listClasses() {
        return jdbcTemplate.queryForList("""
                SELECT c.id, c.school_id, c.grade_id, c.name, g.name AS grade_name, s.name AS school_name
                FROM classes c
                JOIN grades g ON g.id = c.grade_id
                JOIN schools s ON s.id = c.school_id
                ORDER BY c.id
                """);
    }

    public Map<String, Object> getClassDetail(Long classId) {
        Map<String, Object> classroom = jdbcTemplate.queryForMap("""
                SELECT c.id, c.school_id, c.grade_id, c.name, g.name AS grade_name, s.name AS school_name
                FROM classes c
                JOIN grades g ON g.id = c.grade_id
                JOIN schools s ON s.id = c.school_id
                WHERE c.id = ?
                """, classId);

        List<Map<String, Object>> students = jdbcTemplate.queryForList("""
                SELECT st.id, st.name, st.student_no
                FROM class_students cs
                JOIN students st ON st.id = cs.student_id
                WHERE cs.class_id = ?
                ORDER BY st.id
                """, classId);

        List<Map<String, Object>> seatLayouts = jdbcTemplate.queryForList("""
                SELECT id, class_id, rows_count, columns_count
                FROM seat_layouts
                WHERE class_id = ?
                ORDER BY id DESC
                LIMIT 1
                """, classId);

        Map<String, Object> result = new LinkedHashMap<>(classroom);
        result.put("students", students);
        result.put("seatLayout", seatLayouts.isEmpty() ? null : seatLayouts.get(0));
        if (seatLayouts.isEmpty()) {
            result.put("seats", List.of());
        } else {
            result.put("seats", jdbcTemplate.queryForList("""
                    SELECT sa.id, sa.layout_id, sa.student_id, st.name AS student_name, sa.seat_row, sa.seat_column
                    FROM seat_assignments sa
                    JOIN students st ON st.id = sa.student_id
                    WHERE sa.layout_id = ?
                    ORDER BY sa.seat_row, sa.seat_column
                    """, seatLayouts.get(0).get("id")));
        }
        return result;
    }

    @Transactional
    public void assignStudentToClass(Long classId, Long studentId) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO class_students (class_id, student_id) VALUES (?, ?)",
                    classId,
                    studentId
            );
        } catch (DuplicateKeyException exception) {
            throw new BusinessException("学生已在该班级");
        }
    }

    @Transactional
    public void assignTeacherToClass(Long classId, Long teacherId, boolean headTeacher) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO class_teachers (class_id, teacher_id, is_head) VALUES (?, ?, ?)",
                    classId,
                    teacherId,
                    headTeacher ? 1 : 0
            );
        } catch (DuplicateKeyException exception) {
            jdbcTemplate.update(
                    "UPDATE class_teachers SET is_head = ? WHERE class_id = ? AND teacher_id = ?",
                    headTeacher ? 1 : 0,
                    classId,
                    teacherId
            );
        }
    }

    @Transactional
    public Long createSeatLayout(Long classId, int rowsCount, int columnsCount) {
        if (rowsCount <= 0 || columnsCount <= 0) {
            throw new BusinessException("座位行列必须大于 0");
        }
        jdbcTemplate.update(
                "INSERT INTO seat_layouts (class_id, rows_count, columns_count) VALUES (?, ?, ?)",
                classId,
                rowsCount,
                columnsCount
        );
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    @Transactional
    public void assignSeat(Long classId, Long studentId, int seatRow, int seatColumn) {
        Long layoutId = latestLayoutId(classId);
        Map<String, Object> layout = jdbcTemplate.queryForMap(
                "SELECT rows_count, columns_count FROM seat_layouts WHERE id = ?",
                layoutId
        );
        if (seatRow < 1 || seatColumn < 1
                || seatRow > ((Number) layout.get("rows_count")).intValue()
                || seatColumn > ((Number) layout.get("columns_count")).intValue()) {
            throw new BusinessException("座位超出布局范围");
        }
        if (!isStudentInClass(classId, studentId)) {
            throw new BusinessException("学生不在该班级");
        }
        Integer occupied = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM seat_assignments WHERE layout_id = ? AND seat_row = ? AND seat_column = ?",
                Integer.class,
                layoutId,
                seatRow,
                seatColumn
        );
        if (occupied != null && occupied > 0) {
            throw new BusinessException("座位已被占用");
        }

        try {
            jdbcTemplate.update(
                    "INSERT INTO seat_assignments (layout_id, student_id, seat_row, seat_column) VALUES (?, ?, ?, ?)",
                    layoutId,
                    studentId,
                    seatRow,
                    seatColumn
            );
        } catch (DuplicateKeyException exception) {
            throw new BusinessException("学生已有座位");
        }
    }

    @Transactional
    public void bindParentToStudent(Long parentId, Long studentId, String bindCode) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO parent_student_bindings (parent_id, student_id, bind_code, active) VALUES (?, ?, ?, 1)",
                    parentId,
                    studentId,
                    bindCode
            );
        } catch (DuplicateKeyException exception) {
            jdbcTemplate.update(
                    "UPDATE parent_student_bindings SET bind_code = ?, active = 1 WHERE parent_id = ? AND student_id = ?",
                    bindCode,
                    parentId,
                    studentId
            );
        }
    }

    private Long latestLayoutId(Long classId) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM seat_layouts WHERE class_id = ? ORDER BY id DESC LIMIT 1",
                Long.class,
                classId
        );
        if (ids.isEmpty()) {
            throw new BusinessException("班级还没有座位布局");
        }
        return ids.get(0);
    }

    private boolean isStudentInClass(Long classId, Long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM class_students WHERE class_id = ? AND student_id = ?",
                Integer.class,
                classId,
                studentId
        );
        return count != null && count > 0;
    }
}
