package com.codingmonkey.studentmanagement.repositories;

import com.codingmonkey.studentmanagement.domain.entity.SubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface SubjectRepository extends JpaRepository<SubjectEntity, Integer> {

  Optional<SubjectEntity> findBySubjectAndClassNumber(String subject, int classNumber);

  List<SubjectEntity> findSubjectsByClassNumber(int classNumber);
}