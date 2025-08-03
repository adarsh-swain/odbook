package com.odbook.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordUtil {
	
	 private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	    public String hashPassword(String plainPassword) {
	        return encoder.encode(plainPassword);
	    }

	    public boolean matches(String plainPassword, String hashedPassword) {
	        return encoder.matches(plainPassword, hashedPassword);
	    }

}
