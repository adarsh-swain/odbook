package com.odbook.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.odbook.model.User;
import com.odbook.service.LoginService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

	@Autowired
	private LoginService loginService;

	@GetMapping("/register")
	public String userForm() {
		return "userregister";
	}

	@PostMapping("/saveuser")
	public String processUser(@RequestParam("name") String name, @RequestParam("email") String email,
			@RequestParam("mobile") String mobile, @RequestParam("gender") String gender,
			@RequestParam("password") String password, HttpSession session) {

		User user = new User();
		user.setName(name);
		user.setEmail(email);
		user.setMobile(mobile);
		user.setGender(gender);
		user.setPassword(password);
		loginService.saveUser(user);
		session.setAttribute("user", user);
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String showLoginForm(Model model) {
		model.addAttribute("loginUser", new User());
		return "login";
	}

	@PostMapping("/login")
	public String doLogin(@ModelAttribute("user") User formUser, HttpSession session, Model model) {

		String email = formUser.getEmail();
		String password = formUser.getPassword();

		// Login logic
		User loggedInUser = loginService.login(email, password);

		if (loggedInUser != null) {
			session.setAttribute("loggedInUser", loggedInUser);

			// ✅ Check if a ticket is already in session
			if (session.getAttribute("ticket") != null) {
				return "redirect:/payment";
			} else {
				return "redirect:/index"; // or "/dashboard", etc.
			}
		} else {
			model.addAttribute("error", "Invalid email or password");
			return "login";
		}
	}

	
	@GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // ✅ Clears all session attributes
        return "redirect:/login?logout"; // Optional: shows a logout message
    }

}
