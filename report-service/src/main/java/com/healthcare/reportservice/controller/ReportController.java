package com.healthcare.reportservice.controller;

import com.healthcare.reportservice.dto.ReportDto;
import com.healthcare.reportservice.dto.CreateReportRequestDto;
import com.healthcare.reportservice.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ReportDto> createReport(@Valid @RequestBody CreateReportRequestDto requestDto) {
        log.info("Creating report for appointment: {}", requestDto.getAppointmentId());
        ReportDto reportDto = reportService.createReport(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reportDto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
    public ResponseEntity<ReportDto> getReportById(@PathVariable Long id) {
        log.info("Fetching report with id: {}", id);
        ReportDto reportDto = reportService.getReportById(id);
        return ResponseEntity.ok(reportDto);
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PATIENT')")
    public ResponseEntity<List<ReportDto>> getReportsByPatientId(@PathVariable Long patientId) {
        log.info("Fetching reports for patient: {}", patientId);
        List<ReportDto> reports = reportService.getReportsByPatientId(patientId);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<ReportDto>> getReportsByDoctorId(@PathVariable Long doctorId) {
        log.info("Fetching reports for doctor: {}", doctorId);
        List<ReportDto> reports = reportService.getReportsByDoctorId(doctorId);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReportDto>> getReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Fetching reports between {} and {}", startDate, endDate);
        List<ReportDto> reports = reportService.getReportsByDateRange(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ReportDto> updateReport(
            @PathVariable Long id,
            @Valid @RequestBody CreateReportRequestDto requestDto) {
        log.info("Updating report with id: {}", id);
        ReportDto reportDto = reportService.updateReport(id, requestDto);
        return ResponseEntity.ok(reportDto);
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ReportDto> publishReport(@PathVariable Long id) {
        log.info("Publishing report with id: {}", id);
        ReportDto reportDto = reportService.publishReport(id);
        return ResponseEntity.ok(reportDto);
    }

    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
    public ResponseEntity<byte[]> downloadPdfReport(@PathVariable Long id) {
        log.info("Downloading PDF for report: {}", id);
        byte[] pdfContent = reportService.generatePdfReport(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition", "attachment; filename=report_" + id + ".pdf")
                .body(pdfContent);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        log.info("Deleting report with id: {}", id);
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }

}
