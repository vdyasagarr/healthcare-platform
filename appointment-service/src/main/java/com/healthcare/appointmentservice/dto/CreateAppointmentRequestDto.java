package com.healthcare.appointmentservice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAppointmentRequestDto {

    @NotNull(message = "Patient ID is required")
    @Positive(message = "Patient ID must be positive")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    @Positive(message = "Doctor ID must be positive")
    private Long doctorId;

    @NotNull(message = "Appointment date and time is required")
    @FutureOrPresent(message = "Appointment date must be in the present or future")
    private LocalDateTime appointmentDateTime;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

}
