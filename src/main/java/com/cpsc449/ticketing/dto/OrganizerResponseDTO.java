package com.cpsc449.ticketing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizerResponseDTO {
    private Long organizerId;
    private String name;
    private String email;
    private String phone;
}
