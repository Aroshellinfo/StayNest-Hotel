package com.HotelBooking.serviceimpl;

import com.HotelBooking.entity.Booking; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String fromEmailId;

    @Value("${spring.mail.adminname}")
    private String adminEmail;

    public void sendBookingNotificationToAdmin(Booking booking) {

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();

        simpleMailMessage.setFrom(fromEmailId);
        simpleMailMessage.setTo(adminEmail);

        simpleMailMessage.setSubject("New Booking Received : " + booking.getItemName());

        String body =
                "A new booking has been placed.\n\n" +

                        "Booking Details:\n" +
                        "Booking ID: " + booking.getId() + "\n" +
                        "Guest: " + booking.getGuest() + "\n" +
                        "Category: " + booking.getCategory() + "\n" +
                        "Item: " + booking.getItemName() + "\n" +
                        buildStayOrDateLines(booking) +
                        "Amount: " + booking.getAmount() + "\n" +
                        "Status: " + booking.getStatus() + "\n\n" +

                        "Regards,\n" +
                        "Hotel Booking Management System";

        simpleMailMessage.setText(body);

        javaMailSender.send(simpleMailMessage);
    }

    public void sendBookingConfirmationToUser(Booking booking) {

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();

        simpleMailMessage.setFrom(fromEmailId);
        simpleMailMessage.setTo(booking.getUser().getEmail());

        simpleMailMessage.setSubject("Booking Confirmed : " + booking.getItemName());

        String body =
                "Dear " + booking.getGuest() + ",\n\n" +
                        "Thank you for your booking! Here are your booking details:\n\n" +
                        "Booking ID: " + booking.getId() + "\n" +
                        "Category: " + booking.getCategory() + "\n" +
                        "Item: " + booking.getItemName() + "\n" +
                        buildStayOrDateLines(booking) +
                        "Amount Paid: " + booking.getAmount() + "\n" +
                        "Status: " + booking.getStatus() + "\n\n" +

                        "We look forward to hosting you.\n\n" +

                        "Regards,\n" +
                        "Hotel Booking Management Team";

        simpleMailMessage.setText(body);

        javaMailSender.send(simpleMailMessage);
    }

  
    private String buildStayOrDateLines(Booking booking) {
        StringBuilder sb = new StringBuilder();

        if (booking.getCheckIn() != null && booking.getCheckOut() != null) {
            sb.append("Check-in: ").append(booking.getCheckIn()).append("\n");
            sb.append("Check-out: ").append(booking.getCheckOut()).append("\n");
        }

        if (booking.getBookingDate() != null) {
            sb.append("Date: ").append(booking.getBookingDate()).append("\n");
        }

        if (booking.getReservationTime() != null) {
            sb.append("Time: ").append(booking.getReservationTime()).append("\n");
        }

        if (booking.getGuests() != null) {
            sb.append("Guests: ").append(booking.getGuests()).append("\n");
        }

        return sb.toString();
    }
}