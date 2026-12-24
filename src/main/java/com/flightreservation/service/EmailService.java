package com.flightreservation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
  private final JavaMailSender javaMailSender;

  @Value("${spring.mail.username}")
  private String sender;

  public void sendBookingVerificationEmail(
      String recipient, String bookingReference, String verificationCode, int validityMinutes) {
    SimpleMailMessage message = new SimpleMailMessage();

    String emailBody =
            String.join(
                    "%n",
                    "Your booking has been created successfully.",
                    "",
                    "Booking Reference: %s",
                    "Verification Code: %s",
                    "",
                    "This code expires in %d minutes.",
                    "",
                    "Please enter the verification code to confirm your booking.");

    message.setTo(recipient);
    message.setFrom(sender);
    message.setSubject("Flight Booking Verification");
    message.setText(emailBody.formatted(bookingReference, verificationCode, validityMinutes));
    javaMailSender.send(message);
  }
}
