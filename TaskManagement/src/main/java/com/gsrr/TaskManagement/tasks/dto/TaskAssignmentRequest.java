package com.gsrr.TaskManagement.tasks.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskAssignmentRequest {
	 private Integer taskId;
	 private Integer userId;
	 private Integer projectId;
	 private Integer adminId;
}