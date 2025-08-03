package com.odbook.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.google.zxing.WriterException;
import com.odbook.model.Payment;
import com.odbook.model.Ticket;
import com.odbook.model.TicketUserDTO;
import com.odbook.model.User;
import com.odbook.service.TicketService;
import com.odbook.view.PdfService;

import jakarta.servlet.http.HttpSession;

@Controller
@SessionAttributes("loggedInUser")
public class BookingController {

	@Autowired
	private TicketService ticketService;

	@Autowired
	private PdfService pdfService;

	@GetMapping("/index")
	public String home(Model model) {
		model.addAttribute("places",
				new String[] { "Pathani Samanta Planetarium", "Konark Sun Temple", "Nandankanan Zoological Park",
						"Lingaraj Temple", "Dhauli Shanti Stupa", "Udayagiri & Khandagiri Caves", "Chilika Lake",
						"Odisha State Museum" });
		return "index";
	}

	@GetMapping("/ticket")
    public String ticketForm(@RequestParam("place") String place, Model model) {
        model.addAttribute("selectedPlace", place);
        return "ticketregister"; // HTML or JSP for booking ticket
    }

    // Process ticket booking (no login required)
    @PostMapping("/ticket")
    public String processTicket(@RequestParam("place") String place,
                                @RequestParam("visitDate") String visitDate,
                                @RequestParam("noOfTickets") int noOfTickets,
                                @RequestParam("howManyPeople") String howManyPeople,
                                HttpSession session) {

        Ticket ticket = new Ticket();
        ticket.setPlace(place);
        ticket.setVisitDate(visitDate);
        ticket.setNoOfTickets(noOfTickets);
        ticket.setHowManyPeople(howManyPeople);
        ticket.setPaid(false);

        session.setAttribute("ticket", ticket);

        // ✅ Always redirect to /payment, login will be checked there
        return "redirect:/payment";
    }


    @GetMapping("/payment")
    public String paymentForm(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        Ticket ticket = (Ticket) session.getAttribute("ticket");
        if (ticket != null) {
            double amount = ticket.getNoOfTickets() * 50.0; // e.g. Rs. 50 per ticket
            model.addAttribute("amount", amount);
        }
        return "payment"; 
    }

    @PostMapping("/payment")
    public String processPayment(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        Ticket ticket = (Ticket) session.getAttribute("ticket");

        if (ticket != null) {
            ticket.setPaid(true);
            ticket.setMobile(loggedInUser.getMobile());
            ticketService.saveTicket(ticket);

            Payment payment = new Payment();
            payment.setTicketId(ticket.getId());
            payment.setAmount(ticket.getNoOfTickets() * 50.0);
            payment.setPaymentStatus("PAID");
            payment.setPaymentMethod("ONLINE");
            ticketService.savePayment(payment);

            session.setAttribute("ticket", ticket);
            return "redirect:/success";
        }

        return "redirect:/index";
    }

	@GetMapping("/success")
	public String ticketSuccess(@ModelAttribute("loggedInUser") User loggedInUser, HttpSession session, Model model) {
	    Ticket ticket = (Ticket) session.getAttribute("ticket");
	    model.addAttribute("ticket", ticket);
	    model.addAttribute("user", loggedInUser); // ✅ use loggedInUser
	    return "ticket-success";
	}


//	@GetMapping("/download-ticket")
//	public ResponseEntity<InputStreamResource> downloadTicket(@ModelAttribute("loggedInUser") User loggedInUser,
//			@RequestParam String user, @RequestParam String place, @RequestParam String date)
//			throws IOException, WriterException {
//
//		ByteArrayInputStream bis = pdfService.generateTicketPdf(user, place, date);
//
//		HttpHeaders headers = new HttpHeaders();
//		headers.add("Content-Disposition", "attachment; filename=ticket.pdf");
//
//		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF)
//				.body(new InputStreamResource(bis));
//	}
//	
	
	@GetMapping("/download-ticket")
	public ResponseEntity<InputStreamResource> downloadTicket(
	        @RequestParam String user,
	        @RequestParam String place,
	        @RequestParam String date) throws IOException, WriterException {

	    ByteArrayInputStream bis = pdfService.generateTicketPdf(user, place, date);

	    HttpHeaders headers = new HttpHeaders();
	    headers.add("Content-Disposition", "inline; filename=ticket.pdf");

	    return ResponseEntity.ok()
	            .headers(headers)
	            .contentType(MediaType.APPLICATION_PDF)
	            .body(new InputStreamResource(bis));
	}

	
	@GetMapping("/bookings")
	public String getUserBookings(HttpSession session, Model model) {
	    User loggedInUser = (User) session.getAttribute("loggedInUser");
	    String mobile = loggedInUser.getMobile();
	    List<TicketUserDTO> bookings = ticketService.getTicketsByUserMobile(mobile);
	    model.addAttribute("bookings", bookings);
	    return "bookings";
	}


}
