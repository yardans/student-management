package com.codingmonkey.studentmanagement.domain.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record HomeworkRequestDTO(
    @NotBlank @Size(max = 255) String name,
    @NotBlank String subject,
    @Min(1) int classNumber,
    @NotNull LocalDate initialDate,
    @NotNull LocalDate finalDate) {

  @AssertTrue(message = "Final date cannot be before initial date")
  public boolean isDateRangeValid() {
    return initialDate == null || finalDate == null || !finalDate.isBefore(initialDate);
  }
}
