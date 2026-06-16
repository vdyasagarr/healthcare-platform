package com.healthcare.appointmentservice.service.impl;

import com.healthcare.appointmentservice.client.UserServiceClient;
import com.healthcare.appointmentservice.dto.AppointmentDto;
import com.healthcare.appointmentservice.dto.CreateAppointmentRequestDto;
import com.healthcare.appointmentservice.entity.Appointment;
import com.healthcare.appointmentservice.entity.AppointmentStatus;
import com.healthcare.appointmentservice.exception.ResourceNotFoundException;
import com.healthcare.appointmentservice.logging.CorrelationIdHolder;
import com.healthcare.appointmentservice.repository.AppointmentRepository;
import com.healthcare.appointmentservice.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserServiceClient userServiceClient;

    @Override
    public AppointmentDto createAppointment(CreateAppointmentRequestDto requestDto) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Creating appointment for patientId={}, doctorId={} [correlationId: {}]",
            requestDto.getPatientId(), requestDto.getDoctorId(), correlationId);

        try {
            long startTime = System.currentTimeMillis();
            userServiceClient.getUser(requestDto.getPatientId());
            long patientFetchDuration = System.currentTimeMillis() - startTime;
            log.debug("Fetched patient from user-service: patientId={}, duration={}ms [correlationId: {}]",
                requestDto.getPatientId(), patientFetchDuration, correlationId);

            startTime = System.currentTimeMillis();
            userServiceClient.getUser(requestDto.getDoctorId());
            long doctorFetchDuration = System.currentTimeMillis() - startTime;
            log.debug("Fetched doctor from user-service: doctorId={}, duration={}ms [correlationId: {}]",
                requestDto.getDoctorId(), doctorFetchDuration, correlationId);

            log.info("User validation successful [correlationId: {}]", correlationId);
        } catch (Exception e) {
            log.error("User validation failed: {}, patientId={}, doctorId={} [correlationId: {}]",
                e.getMessage(), requestDto.getPatientId(), requestDto.getDoctorId(), correlationId, e);
            throw new ResourceNotFoundException("Invalid patient or doctor ID");
        }

        long createStartTime = System.currentTimeMillis();
        Appointment appointment = Appointment.builder()
                .patientId(requestDto.getPatientId())
                .doctorId(requestDto.getDoctorId())
                .appointmentDateTime(requestDto.getAppointmentDateTime())
                .notes(requestDto.getNotes())
                .status(AppointmentStatus.SCHEDULED)
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);
        long createDuration = System.currentTimeMillis() - createStartTime;
        log.info("Appointment created successfully: appointmentId={}, status=SCHEDULED, duration={}ms [correlationId: {}]",
            savedAppointment.getId(), createDuration, correlationId);
        return mapToDto(savedAppointment);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentDto getAppointmentById(Long id) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching appointment by id: {} [correlationId: {}]", id, correlationId);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Appointment not found: id={} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("Appointment not found with id: " + id);
                });
        return mapToDto(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentDto> getAppointmentsByPatientId(Long patientId) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching appointments by patientId: {} [correlationId: {}]", patientId, correlationId);
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentDto> getAppointmentsByDoctorId(Long doctorId) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching appointments by doctorId: {} [correlationId: {}]", doctorId, correlationId);
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentDto> getAppointmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.debug("Fetching appointments by date range: {} to {} [correlationId: {}]",
            startDate, endDate, correlationId);
        return appointmentRepository.findByAppointmentDateTimeBetween(startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentDto updateAppointment(Long id, CreateAppointmentRequestDto requestDto) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Updating appointment: id={} [correlationId: {}]", id, correlationId);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Appointment not found for update: id={} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("Appointment not found with id: " + id);
                });

        appointment.setAppointmentDateTime(requestDto.getAppointmentDateTime());
        appointment.setNotes(requestDto.getNotes());

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment updated successfully: id={} [correlationId: {}]", updatedAppointment.getId(), correlationId);
        return mapToDto(updatedAppointment);
    }

    @Override
    public AppointmentDto cancelAppointment(Long id) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Cancelling appointment: id={} [correlationId: {}]", id, correlationId);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Appointment not found for cancellation: id={} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("Appointment not found with id: " + id);
                });

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            log.warn("Attempt to cancel already cancelled appointment: id={} [correlationId: {}]", id, correlationId);
            throw new IllegalArgumentException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment cancelledAppointment = appointmentRepository.save(appointment);
        log.info("Appointment cancelled successfully: id={} [correlationId: {}]", cancelledAppointment.getId(), correlationId);
        return mapToDto(cancelledAppointment);
    }

    @Override
    public void deleteAppointment(Long id) {
        String correlationId = CorrelationIdHolder.getCorrelationId();
        log.info("Deleting appointment: id={} [correlationId: {}]", id, correlationId);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Appointment not found for deletion: id={} [correlationId: {}]", id, correlationId);
                    return new ResourceNotFoundException("Appointment not found with id: " + id);
                });

        appointmentRepository.delete(appointment);
        log.info("Appointment deleted successfully: id={} [correlationId: {}]", id, correlationId);
    }

    private AppointmentDto mapToDto(Appointment appointment) {
        return AppointmentDto.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .status(appointment.getStatus())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }

}
