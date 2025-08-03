package com.odbook.serviceImpl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import com.odbook.model.Payment;
import com.odbook.model.Ticket;
import com.odbook.model.TicketUserDTO;
import com.odbook.model.User;
import com.odbook.service.TicketService;

@Service
public class TicketServiceImpl implements TicketService {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	

	@Override
	public void saveTicket(Ticket ticket) {
		String sql = "INSERT INTO ticket (place, visit_date, no_of_tickets, how_many_people, user_id, paid) VALUES (?, ?, ?, ?, ?, ?)";
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(con -> {
			PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, ticket.getPlace());
			ps.setString(2, ticket.getVisitDate());
			ps.setInt(3, ticket.getNoOfTickets());
			ps.setString(4, ticket.getHowManyPeople());
			ps.setString(5, ticket.getMobile());
			ps.setBoolean(6, ticket.isPaid());
			return ps;
		}, keyHolder);
		ticket.setId(keyHolder.getKey().intValue());
	}

	@Override
	public void savePayment(Payment payment) {
		String sql = "INSERT INTO payment (ticket_id, amount, payment_status, payment_method) VALUES (?, ?, ?, ?)";
		jdbcTemplate.update(sql, payment.getTicketId(), payment.getAmount(), payment.getPaymentStatus(),
				payment.getPaymentMethod());
	}
	
	
	@Override
	public List<TicketUserDTO> getTicketsByUserMobile(String mobile) {
	    String sql = "SELECT " +
	            "t.id AS ticket_id, t.place, t.visit_date, t.no_of_tickets, t.how_many_people, t.paid, " +
	            "t.status AS ticket_status, t.created_at AS ticket_created_at, " +
	            "u.id AS user_id, u.name AS user_name, u.email, u.mobile, u.gender, u.status AS user_status, u.created_at AS user_created_at, " +
	            "p.amount, p.payment_method " +
	            "FROM odbook_ticket.ticket t " +
	            "LEFT JOIN odbook_ticket.user u ON t.user_id = u.mobile " +
	            "LEFT JOIN ( " +
	            "    SELECT p1.* FROM odbook_ticket.payment p1 " +
	            "    INNER JOIN ( " +
	            "        SELECT ticket_id, MAX(id) AS max_id FROM odbook_ticket.payment GROUP BY ticket_id " +
	            "    ) p2 ON p1.id = p2.max_id " +
	            ") p ON t.id = p.ticket_id " +
	            "WHERE t.user_id = ?";

	    return jdbcTemplate.query(sql, new Object[]{mobile}, (ResultSet rs, int rowNum) -> {
	        TicketUserDTO dto = new TicketUserDTO();

	        // Ticket Info
	        dto.setTicketId(rs.getInt("ticket_id"));
	        dto.setPlace(rs.getString("place"));
	        dto.setVisitDate(rs.getDate("visit_date"));
	        dto.setNoOfTickets(rs.getInt("no_of_tickets"));
	        dto.setHowManyPeople(rs.getString("how_many_people"));
	        dto.setPaid(rs.getBoolean("paid"));
	        dto.setTicketStatus(rs.getString("ticket_status"));
	        dto.setTicketCreatedAt(rs.getTimestamp("ticket_created_at"));

	        // User Info
	        dto.setUserId(rs.getInt("user_id"));
	        dto.setUserName(rs.getString("user_name"));
	        dto.setEmail(rs.getString("email"));
	        dto.setMobile(rs.getString("mobile"));
	        dto.setGender(rs.getString("gender"));
	        dto.setUserStatus(rs.getString("user_status"));
	        dto.setUserCreatedAt(rs.getTimestamp("user_created_at"));

	        // Payment Info
	        dto.setAmount(rs.getDouble("amount"));
	        dto.setPaymentMethod(rs.getString("payment_method"));

	        return dto;
	    });
	}


	
	

}
