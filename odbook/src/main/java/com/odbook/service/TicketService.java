package com.odbook.service;

import java.util.List;

import com.odbook.model.Payment;
import com.odbook.model.Ticket;
import com.odbook.model.TicketUserDTO;
import com.odbook.model.User;

public interface TicketService {

	void saveTicket(Ticket ticket);

	void savePayment(Payment payment);
	
	public List<TicketUserDTO> getTicketsByUserMobile(String mobile);

}
