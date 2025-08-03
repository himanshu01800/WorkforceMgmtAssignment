package com.example.WorkforceMgmtAssignment.dto;


import com.example.WorkforceMgmtAssignment.common.model.enums.ReferenceType;
import com.example.WorkforceMgmtAssignment.model.Comment;
import com.example.WorkforceMgmtAssignment.model.enums.Priority;
import com.example.WorkforceMgmtAssignment.model.enums.Task;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import lombok.Data;

import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TaskCreateRequest {
    private List<RequestItem> requests;
    @Data
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class RequestItem {
        private Long referenceId;
        private ReferenceType referenceType;
        private Task task;
        private Long assigneeId;
        private Priority priority;
        private Long taskDeadlineTime;
        private List<Comment> comments;
    }
}