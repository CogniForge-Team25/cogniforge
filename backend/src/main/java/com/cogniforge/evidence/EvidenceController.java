
package com.cogniforge.evidence;



import com.cogniforge.evidence.EvidenceService.EvidenceView;

import com.cogniforge.evidence.EvidenceService.EvidenceDetail;
import com.cogniforge.evidence.EvidenceService.EvidenceSummary;
import org.springframework.web.server.ResponseStatusException;

import com.cogniforge.compliance.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evidence")
public class EvidenceController {

    public record SubmitEvidenceRequest(
            @NotNull Long controlId,
            @NotBlank @Size(max = 150) String title,
            @NotBlank String evidenceType,
            @NotNull LocalDate collectedOn,
            @NotNull LocalDate validUntil) {}



    public record ReviewRequest(
            @NotBlank String decision,
            @Size(max = 255) String comment) {}

    private final EvidenceService service;
    private final CurrentUser currentUser;

    public EvidenceController(EvidenceService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

// Adds new evidence to a control. Security Manager and Security Officer only.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SECURITY_MANAGER','SECURITY_OFFICER')")
    public Map<String, Long> submit(@Valid @RequestBody SubmitEvidenceRequest r) {
        long id = service.submit(r.controlId(), r.title(), r.evidenceType(),
                r.collectedOn(), r.validUntil(), currentUser.id());
        return Map.of("id", id);
    }

    
    // All evidence, newest first. Any signed-in user. limit is 1 to 500 (default 500).
    @GetMapping
    public List<EvidenceSummary> list(@RequestParam(required = false) Integer limit,
                                      @RequestParam(required = false) Integer offset) {
        int l = limit == null ? 500 : limit;
        int o = offset == null ? 0 : offset;
        if (l < 1 || l > 500 || o < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limit must be 1 to 500 and offset 0 or more");
        }
        return service.list(l, o);
    }

    // One evidence record, with whether the signed-in user submitted it. Any signed-in user.
    @GetMapping("/{id}")
    public EvidenceDetail detail(@PathVariable long id) {
        return service.detail(id, currentUser.id());
    }

// Approves or rejects evidence. Internal Assessor and Security Manager only.
    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('INTERNAL_ASSESSOR','SECURITY_MANAGER')")
    public void review(@PathVariable long id, @Valid @RequestBody ReviewRequest r) {
        service.review(id, r.decision(), r.comment(), currentUser.id());
    }

// Lists all evidence for one control. Any signed-in user.
    @GetMapping("/control/{controlId}")
    public List<EvidenceView> forControl(@PathVariable long controlId) {
        return service.forControl(controlId);
    }
    
// Counts controls that have approved evidence that has not expired. Any signed-in user.
    @GetMapping("/supported-count")
    public Map<String, Integer> supportedCount() {
        return Map.of("supportedControls", service.supportedControlCount());
    }
}

