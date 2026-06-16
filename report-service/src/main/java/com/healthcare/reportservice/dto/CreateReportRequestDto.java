package com.healthcare.reportservice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReportRequestDto {

    @NotNull(message = "Appointment ID is required")
    @Positive(message = "Appointment ID must be positive")
    private Long appointmentId;

    @NotNull(message = "Patient ID is required")
    @Positive(message = "Patient ID must be positive")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    @Positive(message = "Doctor ID must be positive")
    private Long doctorId;

    @NotBlank(message = "Diagnosis is required")
    @Size(min = 10, max = 2000, message = "Diagnosis must be between 10 and 2000 characters")
    private String diagnosis;

    @Size(max = 2000, message = "Prescription must not exceed 2000 characters")
    private String prescription;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

}
