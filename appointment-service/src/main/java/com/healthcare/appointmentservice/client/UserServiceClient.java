package com.healthcare.appointmentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "user-service", url = "${user-service.url:http://localhost:8081}")
public interface UserServiceClient {

    @GetMapping("/users/{id}")
    Map<String, Object> getUser(@PathVariable Long id);

    @GetMapping("/users/email/{email}")
    Map<String, Object> getUserByEmail(@PathVariable String email);

}
