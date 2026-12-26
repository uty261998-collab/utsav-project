package com.utsavpath.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;

import java.util.Map;
import java.util.HashMap;

@Service
public class Msg91SmsService {

    @Value("${msg91.auth.key:test_auth_key}")
    private String authKey;

    @Value("${msg91.template.id:test_template_id}")
    private String templateId;

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean sendOtp(String mobileNumber, String otpCode) {
        // If no valid template ID is provided, just log to console (useful for development)
        if (templateId == null || templateId.isBlank() || "test_template_id".equals(templateId)) {
            System.out.println("=== MSG91 DEV MODE ===");
            System.out.println("Sending OTP " + otpCode + " to " + mobileNumber);
            return true;
        }

        try {
            // MSG91 Send OTP API endpoint
            String url = "https://control.msg91.com/api/v5/otp?template_id=" + templateId + "&mobile=91" + mobileNumber + "&otp=" + otpCode;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            HttpEntity<String> request = new HttpEntity<>("{}", headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> body = response.getBody();
                if (body != null && "error".equals(body.get("type"))) {
                    System.err.println("MSG91 OTP Failed: " + body.get("message"));
                    return false;
                }
                System.out.println("MSG91 OTP sent successfully to " + mobileNumber);
                return true;
            } else {
                System.err.println("MSG91 OTP Failed: " + response.getBody());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Failed to reach MSG91 API: " + e.getMessage());
            return false;
        }
    }

    public boolean sendWhatsApp(String mobileNumber, String templateName, Map<String, Object> variables) {
        if (templateId == null || templateId.isBlank() || "test_template_id".equals(templateId)) {
            System.out.println("=== MSG91 DEV MODE (WHATSAPP) ===");
            System.out.println("Sending WhatsApp template '" + templateName + "' to " + mobileNumber);
            System.out.println("Variables: " + variables);
            return true;
        }

        try {
            // Simplified MSG91 WhatsApp API call. In production, adapt to actual Msg91 WhatsApp API payload.
            String url = "https://api.msg91.com/api/v5/whatsapp/whatsapp-outbound-message/";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            Map<String, Object> payload = new HashMap<>();
            payload.put("to", "91" + mobileNumber);
            payload.put("type", "template");
            Map<String, Object> template = new HashMap<>();
            template.put("name", templateName);
            // template.put("language", ...);
            payload.put("template", template);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("MSG91 WhatsApp sent successfully to " + mobileNumber);
                return true;
            } else {
                System.err.println("MSG91 WhatsApp Failed: " + response.getBody());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Failed to reach MSG91 WhatsApp API: " + e.getMessage());
            return false;
        }
    }
}
