package com.odbook.service;

import com.odbook.model.User;

public interface LoginService {

	void saveUser(User user);

	User login(String email, String password);

}
