package com.gsrr.TaskManagement.tasks;

import java.util.List;



import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.gsrr.TaskManagement.tasks.dto.FilteringTasksRequest;
import com.gsrr.TaskManagement.tasks.dto.TaskAssignmentRequest;
import com.gsrr.TaskManagement.tasks.dto.TaskDetailsDto;
import com.gsrr.TaskManagement.user.User;
import com.gsrr.TaskManagement.user.dto.UserLoginDto;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

//@RestController
@Controller
//@RequestMapping("/tasks")
public class TaskManagement {

	private final TaskRepository taskRepo;
	private final TaskService taskService;
	private final UserLoginDto userLoginDto;
	public TaskManagement(TaskRepository taskRepo, TaskService taskService, UserLoginDto userLoginDto) {
		super();
		this.taskRepo = taskRepo;
		this.taskService = taskService;
		this.userLoginDto = userLoginDto;
	}

//	 @GetMapping
//	    public String viewTasksPage(Model model) {
//		 //model -- an obj provided by spring to pass data from controller to ur view
//	        model.addAttribute("tasks", taskService.getAllTasks()); // fetch list of tasks
//	        return "tasks"; // maps to tasks.html in templates/
//	    }
//"tasks" in model.addAttribute("tasks", ...) is the name you give the data.
//"tasks" in return "tasks" is the name of the HTML file. They are independent strings but often use the same name by convention.
//${tasks.size()} connects to the Model key "tasks", not to the HTML filename.
	
	@GetMapping("/create_task")
	public String create_task(Model model, HttpSession session) {
		User user = (User) session.getAttribute("loggedUser");
		if(user == null) {
			return "redirect:/login";
		}
		
		model.addAttribute("newTask", new TaskDetailsDto());
		return "addTask";
	}
	
	@PostMapping("/create_task")
	public String create_task(@ModelAttribute @Valid TaskDetailsDto taskdto, HttpSession session) {
		User user = (User) session.getAttribute("loggedUser");
		 if (user == null) {
		        return "redirect:/login";
			    }
		
		    taskService.createTask(user.getId(), taskdto);
		    return "redirect:/tasks";		
	}
	
	 @PostMapping("/admin/add/{id}")
	public ResponseEntity<Task> createTask(@PathVariable(name = "id")Integer adminId, @RequestBody @Valid TaskDetailsDto task) {
		return ResponseEntity.ok(taskService.createTask(adminId, task));
	}
	
	@PutMapping("/updateByTaskId/{id}")
	public ResponseEntity<Task> updateTaskStatusAndPriorityByTaskId(@PathVariable Integer id, @RequestBody TaskUpdateRequest request) {
		return ResponseEntity.ok(taskService.updateTaskStatusAndPriorityByTaskId(id, request));
	}
	

	@PutMapping("/admin/assign")
	public ResponseEntity<Task> assignTask(@RequestBody TaskAssignmentRequest request){
		Task updatedTask = taskService.assignTask(request.getTaskId(), request.getUserId(),request.getProjectId(),request.getAdminId());
		return ResponseEntity.ok(updatedTask);
	}
	
	@PostMapping("/filterByCondition")
	public ResponseEntity<List<Task>> FilterByCondition(@RequestBody FilteringTasksRequest filterRequest) {
		Specification<Task> spec1 = Specification
    			.where(taskService.findByStatus(filterRequest.getStatus()))
    			.and(taskService.findByPriority(filterRequest.getPriority()))
    			.and(taskService.findByUserId(filterRequest.getUserId()))
    			.and(taskService.findByProjectId(filterRequest.getProjectId()));
    List<Task> tasks = taskRepo.findAll(spec1);
    	return ResponseEntity.ok(tasks);
	}
	
	@DeleteMapping("/deleteByTaskId/{id}")
	public ResponseEntity<String> DeleteTaskById(@PathVariable Integer id) {
		taskService.DeleteTaskById(id);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	}
}