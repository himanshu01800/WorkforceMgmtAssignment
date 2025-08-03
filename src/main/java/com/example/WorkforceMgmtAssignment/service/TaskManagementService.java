package com.example.WorkforceMgmtAssignment.service;


import com.example.WorkforceMgmtAssignment.dto.*;
import com.example.WorkforceMgmtAssignment.model.TaskManagement;

import java.util.List;

public interface TaskManagementService {
    List<TaskManagementDto> createTasks(TaskCreateRequest request);
    List<TaskManagementDto> updateTasks(UpdateTaskRequest request);
    String assignByReference(AssignByReferenceRequest request);
    List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);
    TaskManagementDto findTaskById(Long id);
    List<TaskManagementDto> findAll();

    TaskManagementDto updatePriority(UpdatePriorityRequest updatePriorityRequest);
}