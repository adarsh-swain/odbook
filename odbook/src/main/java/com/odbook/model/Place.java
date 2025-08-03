package com.odbook.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Place {
	
	private int id;
    private String name;
    private String location;
    private String imageUrl;

}
