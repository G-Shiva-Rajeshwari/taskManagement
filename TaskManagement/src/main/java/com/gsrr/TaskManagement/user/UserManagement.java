package com.gsrr.TaskManagement.user;

import java.util.ArrayList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.gsrr.TaskManagement.tasks.TaskRepository;
import com.gsrr.TaskManagement.user.dto.UserDetailsDto;
import com.gsrr.TaskManagement.user.dto.UserLoginDto;
import com.gsrr.TaskManagement.user.dto.UserMapper;
import com.gsrr.TaskManagement.user.dto.UserResponseDto;
import com.gsrr.TaskManagement.user.dto.UserUpdateRequest;

import jakarta.servlet.http.HttpSession;

@Controller
//@RequestMapping("/user")
public class UserManagement {
	private UserRepository userRepo;
	private UserService userService;
	private TaskRepository taskRepo;
	private final UserMapper usermapper;
	
	public UserManagement(UserRepository userRepo, UserService userService, UserMapper usermapper) {
		super();
		this.userRepo = userRepo;
		this.userService = userService;
		this.usermapper = usermapper;
	}
	
	//shows form details
	@GetMapping("/register")
	public String getRegisterPage(Model model) {
		model.addAttribute("registerRequest", new UserDetailsDto());
		return "userRegister";
	}
	
	//retreives form data from html
	@PostMapping("/register")
	   public String register(@ModelAttribute("registerRequest") UserDetailsDto user, Model model) {
		   System.out.println("register req: "+user);
		  User registeredUser =  userService.createUser(user);
		   return registeredUser == null? "error" : "redirect:/login";
	   }
	
	//display s login form
	@GetMapping("/login")
	public String getLoginPage(Model model) {
		model.addAttribute("loginRequest", new UserDetailsDto());
		return "userLogin";
	}
	
	//reads vals from the form
	@PostMapping("/login")
	   public String login(@ModelAttribute("loginRequest") UserLoginDto user,HttpSession session, Model model) {
		   System.out.println("login req: "+user);
		  User loginUser =  userRepo.findById(user.getId()).orElse(null);
		   if(loginUser == null) return "error";
		   
		 session.setAttribute("loggedUser", loginUser);
		  System.out.println( session.getAttribute("loggedUser"));
		  
		   return "redirect:/home";
	   }
	
	@GetMapping("/home")
	public String home(HttpSession session, Model model) {
	    User user = (User) session.getAttribute("loggedUser");
	    if (user == null) {
	        return "redirect:/login";
	    }
	    model.addAttribute("user", user);
	    return "home";
	}

	@PostMapping("/add")
	@ResponseBody
	public ResponseEntity<User> createUser(@RequestBody UserDetailsDto user) {
		return ResponseEntity.ok(userService.createUser(user));
	}
	
	@PutMapping("/update/{id}")
	public ResponseEntity<String> updateByUserId(
	        @PathVariable Integer id,
	        @RequestBody UserUpdateRequest request) {

	    userService.updateUser(id, request);
	    return ResponseEntity.ok("User updated successfully");
	}
	
	@DeleteMapping("/deleteByUserId/{id}")
	public ResponseEntity<String> deleteById(@PathVariable Integer id) {
		userService.delById(id);
		return ResponseEntity.ok("User deleted successfully");
	}
	
	@GetMapping("/displayUsers")
	public String displayUserDetails(Model model) {
		List<UserResponseDto> users = userService.displayDetails();
		model.addAttribute("users", users);
		return "displayUsers";
	}
	@GetMapping("/details")
	public ResponseEntity<List<UserResponseDto>> displayDetails(){
		return ResponseEntity.ok(userService.displayDetails());
	}
	
}
