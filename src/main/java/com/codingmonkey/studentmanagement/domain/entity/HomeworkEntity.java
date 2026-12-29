package com.codingmonkey.studentmanagement.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "homework_details")
public class HomeworkEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "homework_id")
  private Integer homeworkId;

  @Column(nullable = false)
  private String name;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "subject_id", nullable = false)
  private SubjectEntity subject;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "teacher_id", nullable = false)
  private TeacherEntity teacher;

  @Column(name = "initial_date", nullable = false)
  private LocalDate initialDate;

  @Column(name = "final_date", nullable = false)
  private LocalDate finalDate;
}
