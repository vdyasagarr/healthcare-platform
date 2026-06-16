package com.healthcare.reportservice.repository;

import com.healthcare.reportservice.entity.Report;
import com.healthcare.reportservice.entity.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByPatientId(Long patientId);

    List<Report> findByDoctorId(Long doctorId);

    List<Report> findByAppointmentId(Long appointmentId);

    List<Report> findByStatus(ReportStatus status);

    List<Report> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

}
