package com.ticketblitz.ipl.dto.admin;

import java.util.List;

public record SeatLayoutRequest(
        Integer totalRows,
        Integer seatsPerRow,
        List<RowPricingRule> pricingRules
) {
}
