package com.codingmonkey.studentmanagement.repositories;

import com.codingmonkey.studentmanagement.domain.entity.HomeworkEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HomeworkRepository extends JpaRepository<HomeworkEntity, Integer> {

  boolean existsByTeacherTeacherId(int teacherId);

  @EntityGraph(attributePaths = {"teacher", "subject"})
  Page<HomeworkEntity> findByTeacherTeacherId(int teacherId, Pageable pageable);

  @EntityGraph(attributePaths = {"teacher", "subject"})
  Page<HomeworkEntity> findBySubjectClassNumber(int classNumber, Pageable pageable);
}
