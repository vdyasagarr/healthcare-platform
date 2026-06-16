package com.healthcare.reportservice.service.impl;

import com.healthcare.reportservice.client.AppointmentServiceClient;
import com.healthcare.reportservice.client.UserServiceClient;
import com.healthcare.reportservice.dto.ReportDto;
import com.healthcare.reportservice.dto.CreateReportRequestDto;
import com.healthcare.reportservice.entity.Report;
import com.healthcare.reportservice.entity.ReportStatus;
import com.healthcare.reportservice.exception.ResourceNotFoundException;
import com.healthcare.reportservice.repository.ReportRepository;
import com.healthcare.reportservice.service.ReportService;
import com.healthcare.reportservice.util.S3Util;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final S3Util s3Util;
    private final UserServiceClient userServiceClient;
    private final AppointmentServiceClient appointmentServiceClient;

    @Override
    public ReportDto createReport(CreateReportRequestDto requestDto) {
        try {
            userServiceClient.getUser(requestDto.getPatientId());
            userServiceClient.getUser(requestDto.getDoctorId());
            appointmentServiceClient.getAppointment(requestDto.getAppointmentId());
            log.info("Cross-service validation successful for patientId: {}, doctorId: {}, appointmentId: {}",
                     requestDto.getPatientId(), requestDto.getDoctorId(), requestDto.getAppointmentId());
        } catch (Exception e) {
            log.error("Cross-service validation failed: {}", e.getMessage());
            throw new ResourceNotFoundException("Invalid appointment, patient, or doctor ID");
        }

        Report report = Report.builder()
                .appointmentId(requestDto.getAppointmentId())
                .patientId(requestDto.getPatientId())
                .doctorId(requestDto.getDoctorId())
                .diagnosis(requestDto.getDiagnosis())
                .prescription(requestDto.getPrescription())
                .notes(requestDto.getNotes())
                .status(ReportStatus.DRAFT)
                .build();

        Report savedReport = reportRepository.save(report);
        log.info("Report created successfully with id: {}", savedReport.getId());
        return mapToDto(savedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportDto getReportById(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));
        return mapToDto(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDto> getReportsByPatientId(Long patientId) {
        return reportRepository.findByPatientId(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDto> getReportsByDoctorId(Long doctorId) {
        return reportRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDto> getReportsByAppointmentId(Long appointmentId) {
        return reportRepository.findByAppointmentId(appointmentId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDto> getReportsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return reportRepository.findByCreatedAtBetween(startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReportDto updateReport(Long id, CreateReportRequestDto requestDto) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));

        if (report.getStatus() != ReportStatus.DRAFT) {
            throw new IllegalArgumentException("Can only update reports in DRAFT status");
        }

        report.setDiagnosis(requestDto.getDiagnosis());
        report.setPrescription(requestDto.getPrescription());
        report.setNotes(requestDto.getNotes());

        Report updatedReport = reportRepository.save(report);
        log.info("Report updated successfully with id: {}", updatedReport.getId());
        return mapToDto(updatedReport);
    }

    @Override
    public ReportDto publishReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));

        if (report.getStatus() == ReportStatus.SENT_TO_PATIENT) {
            throw new IllegalArgumentException("Report is already published");
        }

        byte[] pdfContent = generatePdfReport(id);
        String fileName = "report_" + id + "_" + System.currentTimeMillis() + ".pdf";
        String fileUrl = s3Util.uploadFile(fileName, pdfContent);

        report.setFileUrl(fileUrl);
        report.setStatus(ReportStatus.SENT_TO_PATIENT);

        Report publishedReport = reportRepository.save(report);
        log.info("Report published successfully with id: {} and S3 URL: {}", publishedReport.getId(), fileUrl);
        return mapToDto(publishedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generatePdfReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));

        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, byteArrayOutputStream);

            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("Medical Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("\n"));

            Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            document.add(new Paragraph("Report ID: " + report.getId(), headerFont));
            document.add(new Paragraph("Appointment ID: " + report.getAppointmentId()));
            document.add(new Paragraph("Patient ID: " + report.getPatientId()));
            document.add(new Paragraph("Doctor ID: " + report.getDoctorId()));
            document.add(new Paragraph("Report Date: " + new Date()));

            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Diagnosis:", headerFont));
            document.add(new Paragraph(report.getDiagnosis()));

            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Prescription:", headerFont));
            document.add(new Paragraph(report.getPrescription() != null ? report.getPrescription() : "N/A"));

            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Notes:", headerFont));
            document.add(new Paragraph(report.getNotes() != null ? report.getNotes() : "N/A"));

            document.close();
            log.info("PDF generated successfully for report id: {}", id);
            return byteArrayOutputStream.toByteArray();
        } catch (DocumentException e) {
            log.error("Error generating PDF for report id: {}", id, e);
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }

    @Override
    public void deleteReport(Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));

        if (report.getFileUrl() != null) {
            try {
                s3Util.deleteFile(report.getFileUrl());
            } catch (Exception e) {
                log.warn("Failed to delete S3 file for report id: {}", id, e);
            }
        }

        reportRepository.delete(report);
        log.info("Report deleted successfully with id: {}", id);
    }

    private ReportDto mapToDto(Report report) {
        return ReportDto.builder()
                .id(report.getId())
                .appointmentId(report.getAppointmentId())
                .patientId(report.getPatientId())
                .doctorId(report.getDoctorId())
                .diagnosis(report.getDiagnosis())
                .prescription(report.getPrescription())
                .notes(report.getNotes())
                .fileUrl(report.getFileUrl())
                .status(report.getStatus())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

}
