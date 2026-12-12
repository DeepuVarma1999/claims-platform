package com.claims.claims.service;

import com.claims.claims.dto.AddInfoRequest;
import com.claims.claims.dto.CreateClaimRequest;
import com.claims.claims.dto.ExposureSummary;
import com.claims.claims.dto.TransitionRequest;
import com.claims.claims.model.Claim;
import com.claims.claims.model.ClaimHistory;
import com.claims.claims.model.ClaimStatus;
import com.claims.claims.repo.ClaimHistoryRepository;
import com.claims.claims.repo.ClaimRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClaimService {

    private final ClaimRepository claims;
    private final ClaimHistoryRepository history;

    public ClaimService(ClaimRepository claims, ClaimHistoryRepository history) {
        this.claims = claims;
        this.history = history;
    }

    @Transactional
    public Claim submit(CreateClaimRequest r) {
        Claim claim = new Claim(newClaimNumber(), r.claimantName(), r.claimantEmail(),
                r.market().toUpperCase(), r.claimType(), r.description(),
                r.incidentDate(), r.claimedAmount());
        claims.save(claim);
        history.save(new ClaimHistory(claim.getId(), null, ClaimStatus.SUBMITTED,
                r.claimantEmail(), "Claim submitted"));
        return claim;
    }

    @Transactional(readOnly = true)
    public Claim get(Long id) {
        return claims.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Claim> list(ClaimStatus status, String claimantEmail, String officer) {
        if (claimantEmail != null) {
            return claims.findByClaimantEmailIgnoreCaseOrderByCreatedAtDesc(claimantEmail);
        }
        if (officer != null) {
            return claims.findByAssignedOfficerOrderByCreatedAtAsc(officer);
        }
        if (status != null) {
            return claims.findByStatusOrderByCreatedAtAsc(status);
        }
        return claims.findAll();
    }

    @Transactional(readOnly = true)
    public List<ClaimHistory> history(Long id) {
        get(id); // 404 if the claim does not exist
        return history.findByClaimIdOrderByCreatedAtAsc(id);
    }

    /** An officer picks up a new claim from the queue. */
    @Transactional
    public Claim assign(Long id, String officer) {
        Claim claim = get(id);
        if (claim.getStatus() != ClaimStatus.SUBMITTED) {
            throw conflict("Only SUBMITTED claims can be picked up; this one is " + claim.getStatus());
        }
        move(claim, ClaimStatus.UNDER_REVIEW, officer, "Picked up by " + officer);
        claim.setAssignedOfficer(officer);
        return claim;
    }

    /** The assigned officer moves the claim forward (request info, approve, reject, settle). */
    @Transactional
    public Claim transition(Long id, TransitionRequest r) {
        Claim claim = get(id);
        if (claim.getStatus() == ClaimStatus.SUBMITTED) {
            throw conflict("Claim has not been picked up yet; use the assign endpoint first");
        }
        if (!r.officer().equals(claim.getAssignedOfficer())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Claim is assigned to " + claim.getAssignedOfficer());
        }
        if (r.reserveAmount() != null) {
            claim.setReserveAmount(r.reserveAmount());
        }
        move(claim, r.to(), r.officer(), r.note());
        return claim;
    }

    /** The claimant provides the extra information an officer asked for. */
    @Transactional
    public Claim addInfo(Long id, AddInfoRequest r) {
        Claim claim = get(id);
        if (!claim.getClaimantEmail().equalsIgnoreCase(r.claimantEmail())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This claim belongs to someone else");
        }
        if (claim.getStatus() != ClaimStatus.INFO_REQUESTED) {
            throw conflict("No information has been requested for this claim");
        }
        move(claim, ClaimStatus.UNDER_REVIEW, r.claimantEmail(), r.message());
        return claim;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> workload(String officer) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (ClaimStatus s : ClaimStatus.values()) {
            result.put(s.name(), 0L);
        }
        claims.workload(officer).forEach(row -> result.put(row.getStatus().name(), row.getTotal()));
        return result;
    }

    @Transactional(readOnly = true)
    public ExposureSummary exposure() {
        List<ExposureSummary.MarketExposure> byMarket = claims.exposureByMarket(ClaimStatus.open())
                .stream()
                .map(row -> new ExposureSummary.MarketExposure(
                        row.getMarket(), row.getTotal(), row.getOpenClaims()))
                .toList();
        BigDecimal total = byMarket.stream()
                .map(ExposureSummary.MarketExposure::totalReserve)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long open = byMarket.stream().mapToLong(ExposureSummary.MarketExposure::openClaims).sum();
        return new ExposureSummary(total, open, byMarket);
    }

    private void move(Claim claim, ClaimStatus to, String actor, String note) {
        ClaimStatus from = claim.getStatus();
        if (!from.canMoveTo(to)) {
            throw conflict("Cannot move a claim from " + from + " to " + to);
        }
        claim.setStatus(to);
        history.save(new ClaimHistory(claim.getId(), from, to, actor, note));
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private static String newClaimNumber() {
        return "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
