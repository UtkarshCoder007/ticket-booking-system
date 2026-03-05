package com.ticketblitz.ipl.dto.admin;

import java.math.BigDecimal;

public record RowPricingRule(
        int fromRow,
        int toRow,
        String category,
        BigDecimal price
) {
}
