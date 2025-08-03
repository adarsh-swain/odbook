package com.odbook.model;

import java.sql.Date;
import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TicketUserDTO {
    private int ticketId;
    private String place;
    private Date visitDate;
    private int noOfTickets;
    private String howManyPeople;
    private boolean paid;
    private String ticketStatus;
    private Timestamp ticketCreatedAt;

    private int userId;
    private String userName;
    private String email;
    private String mobile;
    private String gender;
    private String userStatus;
    private Timestamp userCreatedAt;
    private double amount;
    private String paymentMethod;
    

    // Getters and Setters
}

