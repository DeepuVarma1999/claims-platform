package com.claims.claims.dto;

import java.math.BigDecimal;
import java.util.List;

/** What managers need: how much money is at risk on open claims, overall and per market. */
public record ExposureSummary(BigDecimal totalReserve, long openClaims, List<MarketExposure> byMarket) {

    public record MarketExposure(String market, BigDecimal totalReserve, long openClaims) {
    }
}
