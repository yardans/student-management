package com.codingmonkey.studentmanagement.domain.dto.response;

import java.time.LocalDate;

public record HomeworkResponseDTO(
    int homeworkId,
    String name,
    String subject,
    int classNumber,
    int teacherId,
    String teacherName,
    LocalDate initialDate,
    LocalDate finalDate) {
}
