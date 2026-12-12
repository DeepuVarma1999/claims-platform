package com.claims.claims.web;

import com.claims.claims.dto.AddInfoRequest;
import com.claims.claims.dto.AssignRequest;
import com.claims.claims.dto.ClaimResponse;
import com.claims.claims.dto.CreateClaimRequest;
import com.claims.claims.dto.HistoryResponse;
import com.claims.claims.dto.TransitionRequest;
import com.claims.claims.model.ClaimStatus;
import com.claims.claims.service.ClaimService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    // ---- claimant ----

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@Valid @RequestBody CreateClaimRequest request) {
        return ClaimResponse.from(service.submit(request));
    }

    @PostMapping("/{id}/info")
    public ClaimResponse addInfo(@PathVariable Long id, @Valid @RequestBody AddInfoRequest request) {
        return ClaimResponse.from(service.addInfo(id, request));
    }

    // ---- shared ----

    @GetMapping("/{id}")
    public ClaimResponse get(@PathVariable Long id) {
        return ClaimResponse.from(service.get(id));
    }

    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable Long id) {
        return service.history(id).stream().map(HistoryResponse::from).toList();
    }

    /** Filters: claimantEmail (claimant view), officer (my claims), status (e.g. SUBMITTED = queue). */
    @GetMapping
    public List<ClaimResponse> list(@RequestParam(required = false) ClaimStatus status,
                                    @RequestParam(required = false) String claimantEmail,
                                    @RequestParam(required = false) String officer) {
        return service.list(status, claimantEmail, officer).stream().map(ClaimResponse::from).toList();
    }

    // ---- claims officer ----

    @PostMapping("/{id}/assign")
    public ClaimResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return ClaimResponse.from(service.assign(id, request.officer()));
    }

    @PostMapping("/{id}/transition")
    public ClaimResponse transition(@PathVariable Long id, @Valid @RequestBody TransitionRequest request) {
        return ClaimResponse.from(service.transition(id, request));
    }
}
