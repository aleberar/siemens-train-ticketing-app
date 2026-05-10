package com.group11.ticketing_app.service;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
}
