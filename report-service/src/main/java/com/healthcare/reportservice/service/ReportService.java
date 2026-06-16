package com.healthcare.reportservice.service;

import com.healthcare.reportservice.dto.ReportDto;
import com.healthcare.reportservice.dto.CreateReportRequestDto;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportService {

    ReportDto createReport(CreateReportRequestDto requestDto);

    ReportDto getReportById(Long id);

    List<ReportDto> getReportsByPatientId(Long patientId);

    List<ReportDto> getReportsByDoctorId(Long doctorId);

    List<ReportDto> getReportsByAppointmentId(Long appointmentId);

    List<ReportDto> getReportsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    ReportDto updateReport(Long id, CreateReportRequestDto requestDto);

    ReportDto publishReport(Long id);

    byte[] generatePdfReport(Long id);

    void deleteReport(Long id);

}
