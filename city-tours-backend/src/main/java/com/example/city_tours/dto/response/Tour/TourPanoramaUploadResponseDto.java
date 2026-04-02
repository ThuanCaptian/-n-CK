package com.example.city_tours.dto.response.Tour;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TourPanoramaUploadResponseDto {
    private String panorama360Url;
    private Boolean panorama360Enabled;
    private LocalDateTime panorama360UpdatedAt;
}
