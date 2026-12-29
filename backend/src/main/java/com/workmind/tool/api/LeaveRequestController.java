package com.workmind.tool.api;

import com.workmind.tool.application.LeaveRequestWorkflowService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestWorkflowService workflowService;

    public LeaveRequestController(LeaveRequestWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping("/pending")
    public List<PendingLeaveRequestResponse> pending(@AuthenticationPrincipal Jwt jwt) {
        return workflowService.findPending(
                UUID.fromString(jwt.getClaimAsString("organization_id")),
                UUID.fromString(jwt.getClaimAsString("user_id"))
        );
    }

    @PostMapping("/{pendingId}/confirm")
    public LeaveRequestResponse confirm(@PathVariable UUID pendingId, @AuthenticationPrincipal Jwt jwt) {
        return workflowService.confirm(
                pendingId,
                UUID.fromString(jwt.getClaimAsString("organization_id")),
                UUID.fromString(jwt.getClaimAsString("user_id"))
        );
    }

    @PostMapping("/{pendingId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID pendingId, @AuthenticationPrincipal Jwt jwt) {
        workflowService.cancel(
                pendingId,
                UUID.fromString(jwt.getClaimAsString("organization_id")),
                UUID.fromString(jwt.getClaimAsString("user_id"))
        );
    }
}
