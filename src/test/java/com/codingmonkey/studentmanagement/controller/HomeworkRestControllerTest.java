package com.codingmonkey.studentmanagement.controller;

import com.codingmonkey.studentmanagement.domain.entity.StudentEntity;
import com.codingmonkey.studentmanagement.domain.entity.SubjectEntity;
import com.codingmonkey.studentmanagement.domain.entity.TeacherEntity;
import com.codingmonkey.studentmanagement.repositories.StudentRepository;
import com.codingmonkey.studentmanagement.repositories.SubjectRepository;
import com.codingmonkey.studentmanagement.repositories.TeacherRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HomeworkRestControllerTest {

  private static final String TEACHER_HOMEWORK = "/api/teachers/{teacherId}/homework";
  private static final String STUDENT_HOMEWORK = "/api/students/{studentId}/homework";
  private static final String ASSIGNMENT = """
      {
        "name": "Forces",
        "subject": "Science",
        "classNumber": 9,
        "initialDate": "2026-01-10",
        "finalDate": "2026-01-14"
      }
      """;

  @Autowired
  private MockMvc mvc;
  @Autowired
  private EntityManager entityManager;
  @Autowired
  private TeacherRepository teachers;
  @Autowired
  private SubjectRepository subjects;
  @Autowired
  private StudentRepository students;

  private int teacherId;
  private int studentId;

  @BeforeEach
  void setUp() {
    TeacherEntity teacher = new TeacherEntity();
    teacher.setFirstName("Jane");
    teacher.setLastName("Doe");
    teacherId = teachers.save(teacher).getTeacherId();
    studentId = addStudent(9);
    subjects.save(new SubjectEntity(null, "Science", 9));
    subjects.save(new SubjectEntity(null, "Science", 10));
  }

  private int addStudent(int classNumber) {
    StudentEntity student = new StudentEntity();
    student.setClassNumber(classNumber);
    return students.save(student).getStudentId();
  }

  @Test
  void assignmentIsVisibleToTheTeacherAndStudentsInTheSubjectsClass() throws Exception {
    int classmateId = addStudent(9);
    int otherStudentId = addStudent(10);
    int otherTeacherId = teachers.save(new TeacherEntity()).getTeacherId();

    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON).content(ASSIGNMENT))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.homeworkId").isNumber())
        .andExpect(jsonPath("$.teacherId").value(teacherId));

    entityManager.flush();
    entityManager.clear();

    mvc.perform(get(TEACHER_HOMEWORK, teacherId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].name").value("Forces"))
        .andExpect(jsonPath("$.content[0].subject").value("Science"))
        .andExpect(jsonPath("$.content[0].classNumber").value(9));

    mvc.perform(get(STUDENT_HOMEWORK, studentId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].name").value("Forces"))
        .andExpect(jsonPath("$.content[0].teacherName").value("Jane Doe"))
        .andExpect(jsonPath("$.content[0].initialDate").value("2026-01-10"))
        .andExpect(jsonPath("$.content[0].finalDate").value("2026-01-14"));

    mvc.perform(get(STUDENT_HOMEWORK, classmateId)).andExpect(jsonPath("$.content[0].name").value("Forces"));
    mvc.perform(get(STUDENT_HOMEWORK, otherStudentId)).andExpect(jsonPath("$.content").isEmpty());
    mvc.perform(get(TEACHER_HOMEWORK, otherTeacherId)).andExpect(jsonPath("$.content").isEmpty());
  }

  @Test
  void deletingATeacherWithHomeworkKeepsTheAssignmentAndReturnsConflict() throws Exception {
    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON).content(ASSIGNMENT))
        .andExpect(status().isCreated());

    mvc.perform(delete("/api/teachers/{teacherId}", teacherId))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.responseCode").value(409))
        .andExpect(jsonPath("$.message").value("Cannot delete a teacher with assigned homework"));

    entityManager.flush();
    entityManager.clear();
    mvc.perform(get(TEACHER_HOMEWORK, teacherId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].name").value("Forces"));
    mvc.perform(get(STUDENT_HOMEWORK, studentId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].teacherName").value("Jane Doe"));
  }

  @Test
  void deletingATeacherWithoutHomeworkStillSucceeds() throws Exception {
    mvc.perform(delete("/api/teachers/{teacherId}", teacherId))
        .andExpect(status().isNoContent());

    entityManager.flush();
    entityManager.clear();
    assertFalse(teachers.existsById(teacherId));
  }

  @Test
  void pagesAssignmentsByDueDateIncludingSameDayHomework() throws Exception {
    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON).content(ASSIGNMENT))
        .andExpect(status().isCreated());
    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON)
            .content(ASSIGNMENT.replace("Forces", "Motion").replace("2026-01-14", "2026-01-10")))
        .andExpect(status().isCreated());

    mvc.perform(get(STUDENT_HOMEWORK, studentId).param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(2))
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].name").value("Motion"));
    mvc.perform(get(TEACHER_HOMEWORK, teacherId).param("page", "1").param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].name").value("Forces"));
  }

  @Test
  void rejectsInvalidDatesAndBlankNamesBeforeSaving() throws Exception {
    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON)
            .content(ASSIGNMENT.replace("2026-01-14", "2026-01-09")))
        .andExpect(status().isBadRequest());

    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON)
            .content(ASSIGNMENT.replace("Forces", " ")))
        .andExpect(status().isBadRequest());

    mvc.perform(get(TEACHER_HOMEWORK, teacherId)).andExpect(jsonPath("$.content").isEmpty());
  }

  @Test
  void returnsNotFoundForUnknownTeacherStudentOrClassSubjectPair() throws Exception {
    mvc.perform(post(TEACHER_HOMEWORK, -1).contentType(MediaType.APPLICATION_JSON).content(ASSIGNMENT))
        .andExpect(status().isNotFound());
    mvc.perform(post(TEACHER_HOMEWORK, teacherId).contentType(MediaType.APPLICATION_JSON)
            .content(ASSIGNMENT.replace("Science", "Unknown")))
        .andExpect(status().isNotFound());
    mvc.perform(get(TEACHER_HOMEWORK, -1)).andExpect(status().isNotFound());
    mvc.perform(get(STUDENT_HOMEWORK, -1)).andExpect(status().isNotFound());
    mvc.perform(get(STUDENT_HOMEWORK, studentId)).andExpect(jsonPath("$.content").isEmpty());
  }
}
