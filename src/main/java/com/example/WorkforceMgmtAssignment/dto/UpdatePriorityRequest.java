package com.example.WorkforceMgmtAssignment.dto;

import com.example.WorkforceMgmtAssignment.model.enums.Priority;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdatePriorityRequest {
    private Long taskManagementId;
    private Priority priority;
}