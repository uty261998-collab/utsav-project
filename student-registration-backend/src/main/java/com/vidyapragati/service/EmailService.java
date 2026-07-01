package com.vidyapragati.service;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendVerificationEmail(String to, String link) {
        // In a production system, replace this with a real SMTP/email provider.
        System.out.println("Sending verification email to: " + to);
        System.out.println("Verification link: " + link);
    }
}
