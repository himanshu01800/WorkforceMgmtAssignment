package com.example.WorkforceMgmtAssignment.service.impl;

import com.example.WorkforceMgmtAssignment.common.exception.ResourceNotFoundException;
import com.example.WorkforceMgmtAssignment.dto.*;
import com.example.WorkforceMgmtAssignment.mapper.ITaskManagementMapper;
import com.example.WorkforceMgmtAssignment.model.Activity;
import com.example.WorkforceMgmtAssignment.model.Comment;
import com.example.WorkforceMgmtAssignment.model.TaskManagement;
import com.example.WorkforceMgmtAssignment.model.enums.Task;
import com.example.WorkforceMgmtAssignment.model.enums.TaskStatus;
import com.example.WorkforceMgmtAssignment.repository.TaskRepository;
import com.example.WorkforceMgmtAssignment.service.TaskManagementService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {
    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;

    public TaskManagementServiceImpl(TaskRepository taskRepository, ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> findAll() {
     List<TaskManagement> all= taskRepository.findAll();
     List<TaskManagementDto> alldto=all.stream().map(taskMapper::modelToDto).toList();
     return alldto;
    }

    @Override
    public TaskManagementDto updatePriority(UpdatePriorityRequest updatePriorityRequest) {
        return taskRepository.findById(updatePriorityRequest.getTaskManagementId())
                .map(task -> {
                    // Update the priority
                    task.setPriority(updatePriorityRequest.getPriority());

                    // Add activity message
                    List<Activity> activityList = task.getActivities();
                    if (activityList == null) {
                        activityList = new ArrayList<>();
                    }
                    activityList.add(new Activity("Priority changed to " + updatePriorityRequest.getPriority()));
                    task.setActivities(activityList);

                    // Save and return DTO
                    return taskMapper.modelToDto(taskRepository.save(task));
                })
                .orElseThrow(() -> new ResourceNotFoundException(
                        "TaskManagement with ID " + updatePriorityRequest.getTaskManagementId() + " not found."));
    }



    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            newTask.setComments(item.getComments());
            Activity activity=new Activity("new task is created");
            List<Activity> activities=new ArrayList<>();
            activities.add(activity);
            newTask.setActivities(activities);
            createdTasks.add(taskRepository.save(newTask));
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));
            if (item.getTaskStatus() != null) task.setStatus(item.getTaskStatus());
            if (item.getDescription() != null) task.setDescription(item.getDescription());
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override

    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());

        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(
                request.getReferenceId(), request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)
                    .toList();


            if (!tasksOfType.isEmpty()) {
                boolean reassigned = false;

                for (TaskManagement taskToUpdate : tasksOfType) {
                    if (!reassigned) {
                        // Reassign the first one
                        taskToUpdate.setAssigneeId(request.getAssigneeId());
                        taskRepository.save(taskToUpdate);
                        reassigned = true;
                    } else {
                        // Cancel the rest
                        taskToUpdate.setStatus(TaskStatus.CANCELLED);
                        taskRepository.save(taskToUpdate);
                    }
                }

//                for (TaskManagement taskToUpdate : tasksOfType) {
//                    taskToUpdate.setAssigneeId(request.getAssigneeId());
//                    taskRepository.save(taskToUpdate);
//
//            }
            }
            // Create a new task for the new assignee
          else {  TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(request.getReferenceId());
            newTask.setReferenceType(request.getReferenceType());
            newTask.setTask(taskType);
            newTask.setAssigneeId(request.getAssigneeId());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("This is a seed task.");

            String s="new task created";
            List<Comment> list=new ArrayList<>();
            list.add((new Comment(s)));

            newTask.setComments(list);

            String activity="new activity started";
            List<Activity> act=new ArrayList<>();
            act.add(new Activity(activity));
            newTask.setTaskDeadlineTime(System.currentTimeMillis() + 86400000);
            taskRepository.save(newTask);
        }
        }
        return "Tasks reassigned successfully for reference " + request.getReferenceId();
    }


    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        long startMillis = request.getStartDate();
        long endMillis = request.getEndDate();

        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());

        List<TaskManagement> filteredTasks = tasks.stream()
                .filter(task -> {
                    if (task.getStatus() == TaskStatus.CANCELLED || task.getTaskDeadlineTime() == null) {
                        return false;
                    }

                    // Approximate createdAt = deadline - 24 hours
                    long createdAtMillis = task.getTaskDeadlineTime() - 24 * 60 * 60 * 1000;

                    boolean inTimeFrame= createdAtMillis >= startMillis && createdAtMillis <= endMillis;
                    boolean stillOpen=task.getStatus()!=TaskStatus.COMPLETED;
                    return inTimeFrame || stillOpen;

                })
                .collect(Collectors.toList());

        return taskMapper.modelListToDtoList(filteredTasks);
    }

    }


