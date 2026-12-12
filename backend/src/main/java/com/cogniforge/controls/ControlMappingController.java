package com.cogniforge.controls;

import com.cogniforge.controls.ControlMappingService.LinkedRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/controls/{controlId}/requirements")
public class ControlMappingController {

    public record ReplaceMappingRequest(
            @NotNull @Size(max = 200) List<@NotNull Long> requirementIds) {}

    private final ControlMappingService service;

    public ControlMappingController(ControlMappingService service) {
        this.service = service;
    }

        // Lists the requirements linked to a control. Any signed-in user may call it.
    @GetMapping
    public List<LinkedRequirement> list(@PathVariable long controlId) {
        return service.list(controlId);
    }
        // Replaces all links of a control with the list sent. Only Security Manager and Security Officer may call it.
    @PutMapping
    @PreAuthorize("hasAnyRole('SECURITY_MANAGER','SECURITY_OFFICER')")
    public List<LinkedRequirement> replace(@PathVariable long controlId,
                                           @Valid @RequestBody ReplaceMappingRequest request) {
        return service.replace(controlId, request.requirementIds());
    }
}