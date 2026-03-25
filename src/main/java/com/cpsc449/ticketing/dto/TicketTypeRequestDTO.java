package com.cpsc449.ticketing.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TicketTypeRequestDTO {
    private String name;
    private BigDecimal price;
    private Integer quantityAvailable;
}
