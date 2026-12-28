package com.cogniforge.policy;

import com.cogniforge.common.Paging;
import com.cogniforge.compliance.CurrentUser;
import com.cogniforge.policy.PolicyService.Counts;
import com.cogniforge.policy.PolicyService.PolicyDetail;
import com.cogniforge.policy.PolicyService.PolicySummary;
import com.cogniforge.policy.PolicyService.QueueItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// Reads: any signed-in user. Writing: Security Manager or Officer. Reviewing: Security Manager or Executive Reviewer.
@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private static final String WRITERS = "hasAnyRole('SECURITY_MANAGER','SECURITY_OFFICER')";
    private static final String REVIEWERS = "hasAnyRole('SECURITY_MANAGER','EXECUTIVE_REVIEWER')";

    public record CreatePolicyRequest(
            @NotBlank @Size(max = 150) String title,
            @NotBlank @Size(max = 50) String category,
            @NotNull LocalDate effectiveDate,
            @NotNull LocalDate expiryDate,
            @Size(max = 20) String version,
            @Size(max = 255) String changeNote,
            @Size(max = 255) String fileName,
            Long ownerId) {}

    public record NewVersionRequest(
            @NotBlank @Size(max = 20) String version,
            @NotBlank @Size(max = 255) String changeNote,
            @NotNull LocalDate effectiveDate,
            @NotNull LocalDate expiryDate,
            @Size(max = 255) String fileName) {}

    public record ReviewRequest(@NotBlank String decision, @Size(max = 500) String comment) {}

    public record ControlsRequest(@NotNull List<Long> controlIds) {}

    private final PolicyService service;
    private final CurrentUser currentUser;

    public PolicyController(PolicyService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    // POST /api/policies: creates a policy with its first draft version. Writers only. Returns 201 and the new id.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(WRITERS)
    public Map<String, Long> create(@Valid @RequestBody CreatePolicyRequest r) {
        long id = service.create(new PolicyService.NewPolicy(r.title(), r.category(), r.effectiveDate(),
                r.expiryDate(), r.version(), r.changeNote(), r.fileName(), r.ownerId()), currentUser.id());
        return Map.of("id", id);
    }

    // GET /api/policies: one page of policies for the list screen. Any signed-in user.
    @GetMapping
    public List<PolicySummary> list(@RequestParam(required = false) Integer limit,
                                    @RequestParam(required = false) Integer offset) {
        return service.list(Paging.of(limit, offset));
    }

    // GET /api/policies/summary: counts for the cards (draft, in review, approved, expiring).
    @GetMapping("/summary")
    public Counts summary() {
        return service.counts();
    }

    // GET /api/policies/approvals?view=: pending, approved or rejected queue. Any other view gives 400.
    @GetMapping("/approvals")
    public List<QueueItem> approvals(@RequestParam(defaultValue = "pending") String view) {
        return switch (view) {
            case "pending" -> service.approvals();
            case "approved" -> service.reviewedBy(currentUser.id());
            case "rejected" -> service.changesRequested();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown view");
        };
    }

    // GET /api/policies/{id}: one policy with versions and linked controls. Unknown id gives 404.
    @GetMapping("/{id}")
    public PolicyDetail detail(@PathVariable long id) {
        return service.detail(id);
    }

    // POST /api/policies/{id}/versions: adds a new draft version. Writers only. Returns 201 and the version id.
    @PostMapping("/{id}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(WRITERS)
    public Map<String, Long> addVersion(@PathVariable long id, @Valid @RequestBody NewVersionRequest r) {
        long versionId = service.addVersion(id, r.version(), r.changeNote(),
                r.effectiveDate(), r.expiryDate(), r.fileName(), currentUser.id());
        return Map.of("id", versionId);
    }

    // POST /api/policies/versions/{versionId}/submit: sends a version to review. Writers only.
    @PostMapping("/versions/{versionId}/submit")
    @PreAuthorize(WRITERS)
    public void submit(@PathVariable long versionId) {
        service.submit(versionId);
    }

    // POST /api/policies/versions/{versionId}/review: approve or request changes. Reviewers only; the author gets 403.
    @PostMapping("/versions/{versionId}/review")
    @PreAuthorize(REVIEWERS)
    public void review(@PathVariable long versionId, @Valid @RequestBody ReviewRequest r) {
        service.review(versionId, r.decision(), r.comment(), currentUser.id());
    }

    // POST /api/policies/versions/{versionId}/publish: publishes an approved version. Reviewers only.
    @PostMapping("/versions/{versionId}/publish")
    @PreAuthorize(REVIEWERS)
    public void publish(@PathVariable long versionId) {
        service.publish(versionId);
    }

    // PUT /api/policies/{id}/controls: replaces the controls linked to the policy. Writers only.
    @PutMapping("/{id}/controls")
    @PreAuthorize(WRITERS)
    public void setControls(@PathVariable long id, @Valid @RequestBody ControlsRequest r) {
        service.setControls(id, r.controlIds());
    }
}
