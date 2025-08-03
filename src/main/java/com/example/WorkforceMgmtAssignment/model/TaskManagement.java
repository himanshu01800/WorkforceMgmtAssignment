package com.example.WorkforceMgmtAssignment.model;

import com.example.WorkforceMgmtAssignment.common.model.enums.ReferenceType;
import com.example.WorkforceMgmtAssignment.model.enums.Priority;
import com.example.WorkforceMgmtAssignment.model.enums.Task;
import com.example.WorkforceMgmtAssignment.model.enums.TaskStatus;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TaskManagement {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private String description;
    private TaskStatus status;
    private Long assigneeId; // Simplified from Entity for this assignment
    private Long taskDeadlineTime;
    private Priority priority;
    private List<Comment> comments;
    private List<Activity> activities;

}