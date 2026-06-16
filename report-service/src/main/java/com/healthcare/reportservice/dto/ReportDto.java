package com.healthcare.reportservice.dto;

import com.healthcare.reportservice.entity.ReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDto {

    private Long id;
    private Long appointmentId;
    private Long patientId;
    private Long doctorId;
    private String diagnosis;
    private String prescription;
    private String notes;
    private String fileUrl;
    private ReportStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
