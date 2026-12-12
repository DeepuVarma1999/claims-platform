package com.claims.claims.web;

import com.claims.claims.dto.ExposureSummary;
import com.claims.claims.service.ClaimService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ClaimService service;

    public ReportController(ClaimService service) {
        this.service = service;
    }

    /** Officer workload: how many claims in each status are assigned to this officer. */
    @GetMapping("/workload")
    public Map<String, Long> workload(@RequestParam String officer) {
        return service.workload(officer);
    }

    /** Manager view: reserved money on open claims, total and per market. */
    @GetMapping("/exposure")
    public ExposureSummary exposure() {
        return service.exposure();
    }
}
