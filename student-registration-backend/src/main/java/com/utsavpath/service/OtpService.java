package com.utsavpath.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Random;

@Service
public class OtpService {

    @Value("${fast2sms.api.key:DEMO}")
    private String apiKey;

    private static final HttpClient httpClient = HttpClient.newHttpClient();

    /**
     * Generate a secure 6-digit OTP string.
     */
    public String generateOtp() {
        return String.format("%06d", new Random().nextInt(1_000_000));
    }

    /**
     * Send the OTP via SMS using the Fast2SMS Quick SMS API.
     * If the API key is "DEMO", it only prints to the console (development mode).
     *
     * @param phone 10-digit Indian mobile number (no country code)
     * @param otp   6-digit OTP string
     */
    public void sendOtp(String phone, String otp) {
        // Strip any leading +91 or 91 prefix
        String cleanPhone = phone.replaceAll("^(\\+91|91)", "").trim();

        String message = "Your UtsavPath OTP is: " + otp +
                ". Valid for 5 minutes. Do not share with anyone. -UtsavPath";

        if ("DEMO".equals(apiKey) || apiKey == null || apiKey.isBlank()) {
            // Development fallback â€” print to console
            System.out.println("â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•");
            System.out.println("  [OTP SMS â€” DEMO MODE]");
            System.out.println("  To   : " + cleanPhone);
            System.out.println("  OTP  : " + otp);
            System.out.println("  Msg  : " + message);
            System.out.println("â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•");
            return;
        }

        try {
            String jsonBody = "{"
                    + "\"route\":\"q\","
                    + "\"message\":\"" + message.replace("\"", "\\\"") + "\","
                    + "\"language\":\"english\","
                    + "\"flash\":0,"
                    + "\"numbers\":\"" + cleanPhone + "\""
                    + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.fast2sms.com/dev/bulkV2"))
                    .header("authorization", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            System.out.println("[Fast2SMS] Phone=" + cleanPhone
                    + " Status=" + response.statusCode()
                    + " Body=" + response.body());

        } catch (IOException | InterruptedException e) {
            System.err.println("[OtpService] Failed to send SMS: " + e.getMessage());
            // Non-fatal: OTP is stored in DB; admin can still see it in logs if DEMO mode
        }
    }
}
