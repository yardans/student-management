package com.codingmonkey.studentmanagement.controller;

import com.codingmonkey.studentmanagement.domain.dto.request.HomeworkRequestDTO;
import com.codingmonkey.studentmanagement.domain.dto.response.HomeworkResponseDTO;
import com.codingmonkey.studentmanagement.service.HomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static com.codingmonkey.studentmanagement.constant.AppConstants.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
class HomeworkRestController {
  private final HomeworkService homeworkService;

  @Operation(summary = "Assign homework to the class taking a subject")
  @PostMapping(value = "/teachers/{teacherId}/homework", consumes = APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  HomeworkResponseDTO assign(@PathVariable int teacherId, @Valid @RequestBody HomeworkRequestDTO request) {
    return homeworkService.assign(teacherId, request);
  }

  @Operation(summary = "Get homework assigned by a teacher")
  @GetMapping("/teachers/{teacherId}/homework")
  Page<HomeworkResponseDTO> forTeacher(@PathVariable int teacherId,
      @PageableDefault(sort = {"finalDate", "homeworkId"}) Pageable pageable) {
    return homeworkService.forTeacher(teacherId, pageable);
  }

  @Operation(summary = "Get homework for a student's class")
  @GetMapping("/students/{studentId}/homework")
  Page<HomeworkResponseDTO> forStudent(@PathVariable int studentId,
      @PageableDefault(sort = {"finalDate", "homeworkId"}) Pageable pageable) {
    return homeworkService.forStudent(studentId, pageable);
  }
}
