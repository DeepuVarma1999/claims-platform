package com.claims.claims.repo;

import com.claims.claims.model.Claim;
import com.claims.claims.model.ClaimStatus;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByStatusOrderByCreatedAtAsc(ClaimStatus status);

    List<Claim> findByClaimantEmailIgnoreCaseOrderByCreatedAtDesc(String claimantEmail);

    List<Claim> findByAssignedOfficerOrderByCreatedAtAsc(String assignedOfficer);

    @Query("""
            select c.market as market, sum(c.reserveAmount) as total, count(c) as openClaims
            from Claim c
            where c.status in :statuses
            group by c.market
            order by c.market
            """)
    List<MarketExposureRow> exposureByMarket(@Param("statuses") Collection<ClaimStatus> statuses);

    @Query("""
            select c.status as status, count(c) as total
            from Claim c
            where c.assignedOfficer = :officer
            group by c.status
            """)
    List<StatusCountRow> workload(@Param("officer") String officer);

    interface MarketExposureRow {
        String getMarket();
        BigDecimal getTotal();
        Long getOpenClaims();
    }

    interface StatusCountRow {
        ClaimStatus getStatus();
        Long getTotal();
    }
}
