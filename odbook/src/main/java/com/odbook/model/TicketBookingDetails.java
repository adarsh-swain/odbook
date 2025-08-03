package com.odbook.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketBookingDetails {

	private int id;
	private int ticketId;
	private int userId;
	private int paymentId;
	private String status;
	private String createdAt;
	private String updatedAt;

}
