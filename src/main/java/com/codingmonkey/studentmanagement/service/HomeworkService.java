package com.codingmonkey.studentmanagement.service;

import com.codingmonkey.studentmanagement.domain.dto.request.HomeworkRequestDTO;
import com.codingmonkey.studentmanagement.domain.dto.response.HomeworkResponseDTO;
import com.codingmonkey.studentmanagement.domain.entity.HomeworkEntity;
import com.codingmonkey.studentmanagement.domain.entity.SubjectEntity;
import com.codingmonkey.studentmanagement.domain.entity.TeacherEntity;
import com.codingmonkey.studentmanagement.exception.NotFoundException;
import com.codingmonkey.studentmanagement.repositories.HomeworkRepository;
import com.codingmonkey.studentmanagement.repositories.StudentRepository;
import com.codingmonkey.studentmanagement.repositories.SubjectRepository;
import com.codingmonkey.studentmanagement.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HomeworkService {
  private final HomeworkRepository homeworkRepository;
  private final SubjectRepository subjectRepository;
  private final TeacherRepository teacherRepository;
  private final StudentRepository studentRepository;

  @Transactional
  public HomeworkResponseDTO assign(int teacherId, HomeworkRequestDTO request) {
    TeacherEntity teacher = teacherRepository.findById(teacherId)
        .orElseThrow(() -> new NotFoundException("Teacher not found: " + teacherId));
    SubjectEntity subject = subjectRepository.findBySubjectAndClassNumber(request.subject(), request.classNumber())
        .orElseThrow(() -> new NotFoundException("Subject not found for class " + request.classNumber()));

    HomeworkEntity homework = new HomeworkEntity();
    homework.setName(request.name());
    homework.setSubject(subject);
    homework.setTeacher(teacher);
    homework.setInitialDate(request.initialDate());
    homework.setFinalDate(request.finalDate());
    return toResponse(homeworkRepository.save(homework));
  }

  public Page<HomeworkResponseDTO> forTeacher(int teacherId, Pageable pageable) {
    if (!teacherRepository.existsById(teacherId)) {
      throw new NotFoundException("Teacher not found: " + teacherId);
    }
    return homeworkRepository.findByTeacherTeacherId(teacherId, pageable).map(this::toResponse);
  }

  public Page<HomeworkResponseDTO> forStudent(int studentId, Pageable pageable) {
    int classNumber = studentRepository.findById(studentId)
        .orElseThrow(() -> new NotFoundException("Student not found: " + studentId))
        .getClassNumber();
    return homeworkRepository.findBySubjectClassNumber(classNumber, pageable).map(this::toResponse);
  }

  private HomeworkResponseDTO toResponse(HomeworkEntity homework) {
    TeacherEntity teacher = homework.getTeacher();
    SubjectEntity subject = homework.getSubject();
    return new HomeworkResponseDTO(homework.getHomeworkId(), homework.getName(),
        subject.getSubject(), subject.getClassNumber(), teacher.getTeacherId(),
        teacher.getFirstName() + " " + teacher.getLastName(), homework.getInitialDate(), homework.getFinalDate());
  }
}
