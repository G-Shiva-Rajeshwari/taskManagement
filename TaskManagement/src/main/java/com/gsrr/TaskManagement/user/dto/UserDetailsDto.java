package com.gsrr.TaskManagement.user.dto;

import org.springframework.stereotype.Component;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserDetailsDto{
	@NotBlank
	private Integer id;
	@NotBlank
	private String name;
	@NotBlank
	private String pass_word;
	@NotBlank
	private String email;
	@NotBlank
	private String role;
	
	
}
