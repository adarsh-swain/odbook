package com.odbook.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {
	private int id;
    private int ticketId;
    private double amount;
    private String paymentStatus;
    private String paymentMethod;
    private String createdAt;
    private String updatedAt;

}
