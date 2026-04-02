package com.example.city_tours.dto.request.PassTicket;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreatePassTicketListingRequestDto {

    private Long tourBookingId;

    private String note;
}
