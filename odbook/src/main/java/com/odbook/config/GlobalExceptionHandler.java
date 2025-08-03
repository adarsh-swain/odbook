package com.odbook.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {
	
	 @ExceptionHandler(Exception.class)
	    public String handleException(Exception ex, HttpServletRequest request, Model model) {
	        System.err.println("Exception occurred: " + ex.getMessage());
	        model.addAttribute("errorMessage", "Something went wrong. Please try again.");
	        return "redirect:/index";
	    }

}
