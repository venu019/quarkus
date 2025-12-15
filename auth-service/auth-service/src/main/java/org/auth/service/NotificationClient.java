//package org.auth.service;
//
//import org.auth.dto.EmailRequest;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
//@FeignClient(name = "notification-service", url = "http://localhost:8082") // Replace with actual Notification Service host:port
//public interface NotificationClient {
//    @PostMapping("/api/notify/send")
//    void sendEmail(@RequestBody EmailRequest emailRequest);
//}
