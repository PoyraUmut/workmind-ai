package com.workmind.tool;

import com.workmind.tool.api.PendingLeaveRequestResponse;
import com.workmind.tool.application.LeaveRequestWorkflowService;
import org.springframework.ai.tool.annotation.Tool;

import java.util.UUID;

public class LeaveRequestTools {

    private final UUID organizationId;
    private final UUID userId;
    private final UUID conversationId;
    private final LeaveRequestWorkflowService workflowService;

    public LeaveRequestTools(UUID organizationId, UUID userId, UUID conversationId,
                             LeaveRequestWorkflowService workflowService) {
        this.organizationId = organizationId;
        this.userId = userId;
        this.conversationId = conversationId;
        this.workflowService = workflowService;
    }

    @Tool(name = "prepareLeaveRequest",
            description = "Prepare a leave request draft for the currently authenticated employee. "
                    + "Use only when the user explicitly asks to submit or create a leave request and has provided "
                    + "a start date, end date, and reason. Dates must use YYYY-MM-DD. This tool DOES NOT submit "
                    + "the request. The employee must explicitly confirm the draft in the application before it is submitted.")
    public PendingLeaveRequestResponse prepareLeaveRequest(String startDate, String endDate, String reason) {
        return workflowService.prepare(organizationId, userId, conversationId, startDate, endDate, reason);
    }
}
