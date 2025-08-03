package com.odbook.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {
	
	 private int id;
	    private String place;
	    private String visitDate;
	    private int noOfTickets;
	    private String howManyPeople;
	    private int userId;
	    private boolean paid;
	    private String status;
	    private String createdAt;
	    private String updatedAt;
	    private String mobile;

}
