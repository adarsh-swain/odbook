package com.odbook.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

	 private int id;
	    private String name;
	    private String email;
	    private String mobile;
	    private String gender;
	    private String status;
	    private String createdAt;
	    private String updatedAt;
	    private String password;
	    
	    
}
