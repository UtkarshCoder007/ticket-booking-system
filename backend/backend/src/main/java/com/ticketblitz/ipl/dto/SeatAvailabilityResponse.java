package com.ticketblitz.ipl.dto;

import java.math.BigDecimal;

public class SeatAvailabilityResponse {

    private final Long id;
    private final String row;
    private final int number;
    private final String category;
    private final BigDecimal price;
    private final String status;

    public SeatAvailabilityResponse(Long id,
                                    String row,
                                    int number,
                                    String category,
                                    BigDecimal price,
                                    String status) {
        this.id = id;
        this.row = row;
        this.number = number;
        this.category = category;
        this.price = price;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }
}
