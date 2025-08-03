package com.example.WorkforceMgmtAssignment.dto;


import com.example.WorkforceMgmtAssignment.common.model.enums.ReferenceType;
import com.example.WorkforceMgmtAssignment.model.Activity;
import com.example.WorkforceMgmtAssignment.model.Comment;
import com.example.WorkforceMgmtAssignment.model.enums.Priority;
import com.example.WorkforceMgmtAssignment.model.enums.Task;
import com.example.WorkforceMgmtAssignment.model.enums.TaskStatus;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TaskManagementDto {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private String description;
    private TaskStatus status;
    private Long assigneeId;
    private Long taskDeadlineTime;
    private Priority priority;
    private List<Activity> activity;
    private List<Comment> comments;
}