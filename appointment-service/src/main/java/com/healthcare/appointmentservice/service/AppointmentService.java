package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.dto.AppointmentDto;
import com.healthcare.appointmentservice.dto.CreateAppointmentRequestDto;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService {

    AppointmentDto createAppointment(CreateAppointmentRequestDto requestDto);

    AppointmentDto getAppointmentById(Long id);

    List<AppointmentDto> getAppointmentsByPatientId(Long patientId);

    List<AppointmentDto> getAppointmentsByDoctorId(Long doctorId);

    List<AppointmentDto> getAppointmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    AppointmentDto updateAppointment(Long id, CreateAppointmentRequestDto requestDto);

    AppointmentDto cancelAppointment(Long id);

    void deleteAppointment(Long id);

}
