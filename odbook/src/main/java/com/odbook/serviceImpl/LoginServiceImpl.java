package com.odbook.serviceImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.odbook.config.PasswordUtil;
import com.odbook.model.User;
import com.odbook.service.LoginService;

@Repository
public class LoginServiceImpl implements LoginService {

	@Autowired
	private PasswordUtil passwordUtil;

//	@Autowired
//	private JdbcTemplate jdbcTemplate;

	@Autowired
	private DataSource dataSource;

	@Override
	public void saveUser(User user) {
		try (Connection con = dataSource.getConnection()) {
			String sql = "INSERT INTO user (name, email, mobile, gender, password) VALUES (?, ?, ?, ?, ?)";
			PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, user.getName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getMobile());
			ps.setString(4, user.getGender());
			ps.setString(5, passwordUtil.hashPassword(user.getPassword()));

			int rows = ps.executeUpdate();

			if (rows > 0) {
				ResultSet rs = ps.getGeneratedKeys();
				if (rs.next()) {
					user.setId(rs.getInt(1));
				}
			}

			ps.close();
		} catch (SQLException e) {
			e.printStackTrace(); // log this instead in production
		}
	}

	@Override
	public User login(String email, String rawPassword) {
		User user = null;
		try (Connection con = dataSource.getConnection()) {
			String sql = "SELECT * FROM user WHERE email = ?";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				String hashedPassword = rs.getString("password");
				if (passwordUtil.matches(rawPassword, hashedPassword)) {
					user = new User();
					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setEmail(rs.getString("email"));
					user.setMobile(rs.getString("mobile"));
					user.setGender(rs.getString("gender"));
					user.setPassword(hashedPassword);
				}
			}

			rs.close();
			ps.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return user;
	}

}
