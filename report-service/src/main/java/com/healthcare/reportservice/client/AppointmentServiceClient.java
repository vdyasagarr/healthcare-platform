package com.healthcare.reportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "appointment-service", url = "${appointment-service.url:http://localhost:8082}")
public interface AppointmentServiceClient {

    @GetMapping("/appointments/{id}")
    Map<String, Object> getAppointment(@PathVariable Long id);

}
