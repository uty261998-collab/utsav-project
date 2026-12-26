package com.utsavpath.service;

import com.utsavpath.entity.Booking;
import com.utsavpath.entity.NotificationLog;
import com.utsavpath.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {

    @Autowired
    private EmailService emailService;

    @Autowired
    private Msg91SmsService msg91SmsService;

    @Autowired
    private NotificationLogRepository notificationLogRepository;

    @Async
    public void notifyMentorNewBooking(Booking booking) {
        String mentorEmail = booking.getMentorEmail();
        String mentorPhone = booking.getMentorPhone();
        
        String subject = "New Booking Request: " + booking.getStudentName();
        String text = String.format("Hello %s,\n\nYou have a new session request from %s.\nDate & Time: %s at %s\nSubject/Topic: %s\n\nPlease log in to your dashboard to approve or reject this booking.\n\nThank you,\nUtsavPath Team",
                booking.getMentorName(), booking.getStudentName(), booking.getScheduledDate(), booking.getScheduledTime(), booking.getStudentGoal());
        
        boolean emailSent = emailService.sendEmail(mentorEmail, subject, text);
        saveLog(booking.getId(), "MENTOR", mentorEmail, "EMAIL", "BOOKING_CREATED", emailSent, null);

        if (mentorPhone != null && !mentorPhone.isEmpty()) {
            Map<String, Object> variables = new HashMap<>();
            variables.put("student_name", booking.getStudentName());
            variables.put("date", booking.getScheduledDate());
            variables.put("time", booking.getScheduledTime());
            boolean smsSent = msg91SmsService.sendWhatsApp(mentorPhone, "mentor_new_booking", variables);
            saveLog(booking.getId(), "MENTOR", mentorPhone, "WHATSAPP", "BOOKING_CREATED", smsSent, null);
        }
    }

    @Async
    public void notifyStudentBookingApproved(Booking booking) {
        String studentEmail = booking.getStudentEmail();
        String studentPhone = booking.getStudentPhone();
        
        String subject = "Booking Approved: " + booking.getMentorName();
        String text = String.format("Hello %s,\n\nYour session with %s has been APPROVED.\nDate & Time: %s at %s\nMeet Link: %s\n\nThank you,\nUtsavPath Team",
                booking.getStudentName(), booking.getMentorName(), booking.getScheduledDate(), booking.getScheduledTime(), booking.getMeetLink() != null ? booking.getMeetLink() : "To be provided");
        
        boolean emailSent = emailService.sendEmail(studentEmail, subject, text);
        saveLog(booking.getId(), "STUDENT", studentEmail, "EMAIL", "BOOKING_APPROVED", emailSent, null);

        if (studentPhone != null && !studentPhone.isEmpty()) {
            Map<String, Object> variables = new HashMap<>();
            variables.put("mentor_name", booking.getMentorName());
            variables.put("date", booking.getScheduledDate());
            variables.put("time", booking.getScheduledTime());
            boolean smsSent = msg91SmsService.sendWhatsApp(studentPhone, "student_booking_approved", variables);
            saveLog(booking.getId(), "STUDENT", studentPhone, "WHATSAPP", "BOOKING_APPROVED", smsSent, null);
        }
    }

    @Async
    public void notifyStudentBookingRejected(Booking booking) {
        String studentEmail = booking.getStudentEmail();
        String studentPhone = booking.getStudentPhone();
        
        String subject = "Booking Update from UtsavPath";
        String text = String.format("Hello %s,\n\nUnfortunately, your requested session with %s for %s at %s could not be accepted at this time.\nPlease select another slot or another mentor.\n\nThank you,\nUtsavPath Team",
                booking.getStudentName(), booking.getMentorName(), booking.getScheduledDate(), booking.getScheduledTime());
        
        boolean emailSent = emailService.sendEmail(studentEmail, subject, text);
        saveLog(booking.getId(), "STUDENT", studentEmail, "EMAIL", "BOOKING_REJECTED", emailSent, null);

        if (studentPhone != null && !studentPhone.isEmpty()) {
            Map<String, Object> variables = new HashMap<>();
            variables.put("mentor_name", booking.getMentorName());
            boolean smsSent = msg91SmsService.sendWhatsApp(studentPhone, "student_booking_rejected", variables);
            saveLog(booking.getId(), "STUDENT", studentPhone, "WHATSAPP", "BOOKING_REJECTED", smsSent, null);
        }
    }

    @Async
    public void notifyBookingCancelled(Booking booking, String cancelledBy) {
        String recipientEmail = "STUDENT".equals(cancelledBy) ? booking.getMentorEmail() : booking.getStudentEmail();
        String recipientPhone = "STUDENT".equals(cancelledBy) ? booking.getMentorPhone() : booking.getStudentPhone();
        String recipientType = "STUDENT".equals(cancelledBy) ? "MENTOR" : "STUDENT";
        
        String subject = "Booking Cancelled";
        String text = String.format("Hello,\n\nThe session on %s at %s has been cancelled by the %s.\nReason: %s\n\nThank you,\nUtsavPath Team",
                booking.getScheduledDate(), booking.getScheduledTime(), cancelledBy.toLowerCase(), booking.getCancellationReason() != null ? booking.getCancellationReason() : "No reason provided");
        
        boolean emailSent = emailService.sendEmail(recipientEmail, subject, text);
        saveLog(booking.getId(), recipientType, recipientEmail, "EMAIL", "BOOKING_CANCELLED", emailSent, null);

        if (recipientPhone != null && !recipientPhone.isEmpty()) {
            Map<String, Object> variables = new HashMap<>();
            variables.put("date", booking.getScheduledDate());
            variables.put("time", booking.getScheduledTime());
            boolean smsSent = msg91SmsService.sendWhatsApp(recipientPhone, "booking_cancelled", variables);
            saveLog(booking.getId(), recipientType, recipientPhone, "WHATSAPP", "BOOKING_CANCELLED", smsSent, null);
        }
    }

    private void saveLog(Long bookingId, String recipientType, String recipientIdentifier, String notificationType, String eventType, boolean success, String errorMessage) {
        NotificationLog log = new NotificationLog();
        log.setBookingId(bookingId);
        log.setRecipientType(recipientType);
        log.setRecipientIdentifier(recipientIdentifier);
        log.setNotificationType(notificationType);
        log.setEventType(eventType);
        log.setStatus(success ? "SENT" : "FAILED");
        log.setErrorMessage(errorMessage);
        notificationLogRepository.save(log);
    }
}
