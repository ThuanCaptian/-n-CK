package com.example.city_tours.service;

import com.example.city_tours.dto.request.Tour.CreateTourRequestDto;
import com.example.city_tours.dto.request.Tour.UpdateTourPanoramaRequestDto;
import com.example.city_tours.dto.request.Tour.UpdateTourRequestDto;
import com.example.city_tours.dto.request.TourLocation.CreateTourLocationRequestDto;
import com.example.city_tours.dto.request.TourLocation.UpdateTourLocationRequestDto;
import com.example.city_tours.dto.request.TourTime.CreateTourTimeRequestDto;
import com.example.city_tours.dto.request.TourTime.UpdateTourTimeRequestDto;
import com.example.city_tours.dto.response.Tour.CreateTourResponseDto;
import com.example.city_tours.dto.response.Tour.GetAllToursResponseDto;
import com.example.city_tours.dto.response.Tour.GetTourByIdResponseDto;
import com.example.city_tours.dto.response.Tour.TourPanoramaUploadResponseDto;
import com.example.city_tours.dto.response.Tour.UpdateTourResponseDto;
import com.example.city_tours.dto.response.TourLocation.GetATourLocationResponseDto;
import com.example.city_tours.dto.response.TourTime.GetATourTimeResponseDto;
import com.example.city_tours.dto.response.User.PageResponseDto;
import com.example.city_tours.entity.Tour;
import com.example.city_tours.entity.TourLocation;
import com.example.city_tours.entity.TourTime;
import com.example.city_tours.enums.ActiveStatus;
import com.example.city_tours.enums.BookedStatus;
import com.example.city_tours.exception.ResourceCanNotBeDeletedException;
import com.example.city_tours.exception.ResourceNotFoundException;
import com.example.city_tours.repository.TourBookingRepository;
import com.example.city_tours.repository.TourLocationRepository;
import com.example.city_tours.repository.TourRepository;
import com.example.city_tours.repository.TourTimeRepository;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class TourServiceImpl implements TourService {
    private static final long MAX_PANORAMA_SIZE_BYTES = 20L * 1024 * 1024;
    private static final double MIN_PANORAMA_RATIO = 1.8;
    private static final double MAX_PANORAMA_RATIO = 2.2;

    private final TourRepository tourRepository;
    private final TourTimeRepository tourTimeRepository;
    private final TourLocationRepository tourLocationRepository;
    private final TourBookingRepository tourBookingRepository;
    private final CloudinaryService cloudinaryService;

    @Override
    public CreateTourResponseDto createTour(CreateTourRequestDto requestDto) {
        Tour tour = new Tour();
        tour.setCode(requestDto.getCode());
        tour.setName(requestDto.getName());
        tour.setDescription(requestDto.getDescription());
        tour.setDetail(requestDto.getDetail());
        tour.setRating(0.0);
        tour.setNumberOfRating(0);
        tour.setPriceAdult(requestDto.getPriceAdult());
        tour.setPriceChild(requestDto.getPriceChild());
        tour.setPriceBaby(requestDto.getPriceBaby());
        tour.setDiscount(requestDto.getDiscount());
        tour.setDepart(requestDto.getDepart());
        tour.setAdults(requestDto.getAdults());
        tour.setChildren(requestDto.getChildren());
        tour.setBaby(requestDto.getBaby());
        tour.setThumbnail(requestDto.getThumbnail());
        applyPanoramaFields(tour, requestDto.getPanorama360Url());
        tour.setBookedStatus(BookedStatus.NOT_BOOKED);
        tour.setActiveStatus(ActiveStatus.ACTIVE);
        tour.setCreatedAt(LocalDateTime.now());
        tour.setUpdatedAt(LocalDateTime.now());

        Tour savedTour = tourRepository.save(tour);

        Set<TourTime> tourTimes = new HashSet<>();
        if (requestDto.getTourTimes() != null) {
            for (CreateTourTimeRequestDto tourTimeRequestDto : requestDto.getTourTimes()) {
                TourTime savedTourTime = new TourTime();
                savedTourTime.setStartDate(tourTimeRequestDto.getStartDate());
                savedTourTime.setEndDate(tourTimeRequestDto.getEndDate());
                savedTourTime.setTour(savedTour);
                tourTimes.add(savedTourTime);
            }
        }

        tourTimeRepository.saveAll(tourTimes);
        savedTour.setTourTimes(tourTimes);

        Set<TourLocation> tourLocations = new HashSet<>();
        if (requestDto.getTourLocations() != null) {
            for (CreateTourLocationRequestDto tourLocationRequestDto : requestDto.getTourLocations()) {
                TourLocation savedTourLocation = new TourLocation();
                savedTourLocation.setStartPoint(tourLocationRequestDto.getStartPoint());
                savedTourLocation.setEndPoint(tourLocationRequestDto.getEndPoint());
                savedTourLocation.setCoordinatesStartPoint(tourLocationRequestDto.getCoordinatesStartPoint());
                savedTourLocation.setCoordinatesEndPoint(tourLocationRequestDto.getCoordinatesEndPoint());
                savedTourLocation.setTour(savedTour);
                tourLocations.add(savedTourLocation);
            }
        }

        tourLocationRepository.saveAll(tourLocations);
        savedTour.setTourLocations(tourLocations);

        Tour updatedTour = tourRepository.save(savedTour);
        return mapCreateTourResponse(updatedTour);
    }

    @Override
    public UpdateTourResponseDto updateTour(Long tourId, UpdateTourRequestDto requestDto) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        tour.setName(requestDto.getName());
        tour.setDescription(requestDto.getDescription());
        tour.setDetail(requestDto.getDetail());
        tour.setDepart(requestDto.getDepart());
        tour.setPriceAdult(requestDto.getPriceAdult());
        tour.setPriceChild(requestDto.getPriceChild());
        tour.setPriceBaby(requestDto.getPriceBaby());
        tour.setDiscount(requestDto.getDiscount());
        tour.setAdults(requestDto.getAdults());
        tour.setChildren(requestDto.getChildren());
        tour.setBaby(requestDto.getBaby());
        tour.setBookedStatus(BookedStatus.valueOf(requestDto.getBookedStatus()));
        tour.setActiveStatus(ActiveStatus.valueOf(requestDto.getActiveStatus()));
        tour.setThumbnail(requestDto.getThumbnail());
        if (requestDto.getPanorama360Url() != null) {
            applyPanoramaFields(tour, requestDto.getPanorama360Url());
        }
        tour.setUpdatedAt(LocalDateTime.now());

        Set<UpdateTourTimeRequestDto> tourTimeRequests = requestDto.getTourTimes();
        Set<TourTime> existingTourTimes = tour.getTourTimes();
        if (existingTourTimes == null) {
            existingTourTimes = new HashSet<>();
            tour.setTourTimes(existingTourTimes);
        }

        if (tourTimeRequests != null) {
            for (UpdateTourTimeRequestDto tourTimeRequest : tourTimeRequests) {
                if (tourTimeRequest.getId() != null) {
                    boolean found = false;
                    for (TourTime existingTourTime : existingTourTimes) {
                        if (existingTourTime.getId() != null && existingTourTime.getId().equals(tourTimeRequest.getId())) {
                            existingTourTime.setStartDate(tourTimeRequest.getStartDate());
                            existingTourTime.setEndDate(tourTimeRequest.getEndDate());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        throw new ResourceNotFoundException("TourTime not found");
                    }
                } else {
                    TourTime newTourTime = new TourTime();
                    newTourTime.setStartDate(tourTimeRequest.getStartDate());
                    newTourTime.setEndDate(tourTimeRequest.getEndDate());
                    newTourTime.setTour(tour);
                    existingTourTimes.add(newTourTime);
                }
            }
        }

        Set<UpdateTourLocationRequestDto> tourLocationRequests = requestDto.getTourLocations();
        Set<TourLocation> existingTourLocations = tour.getTourLocations();
        if (existingTourLocations == null) {
            existingTourLocations = new HashSet<>();
            tour.setTourLocations(existingTourLocations);
        }

        if (tourLocationRequests != null) {
            for (UpdateTourLocationRequestDto tourLocationRequest : tourLocationRequests) {
                if (tourLocationRequest.getId() != null) {
                    boolean found = false;
                    for (TourLocation existingTourLocation : existingTourLocations) {
                        if (existingTourLocation.getId() != null && existingTourLocation.getId().equals(tourLocationRequest.getId())) {
                            existingTourLocation.setStartPoint(tourLocationRequest.getStartPoint());
                            existingTourLocation.setEndPoint(tourLocationRequest.getEndPoint());
                            existingTourLocation.setCoordinatesStartPoint(tourLocationRequest.getCoordinatesStartPoint());
                            existingTourLocation.setCoordinatesEndPoint(tourLocationRequest.getCoordinatesEndPoint());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        throw new ResourceNotFoundException("Tour locations not found");
                    }
                } else {
                    TourLocation newTourLocation = new TourLocation();
                    newTourLocation.setStartPoint(tourLocationRequest.getStartPoint());
                    newTourLocation.setEndPoint(tourLocationRequest.getEndPoint());
                    newTourLocation.setCoordinatesStartPoint(tourLocationRequest.getCoordinatesStartPoint());
                    newTourLocation.setCoordinatesEndPoint(tourLocationRequest.getCoordinatesEndPoint());
                    newTourLocation.setTour(tour);
                    existingTourLocations.add(newTourLocation);
                }
            }
        }

        Tour updatedTour = tourRepository.save(tour);
        return mapUpdateTourResponse(updatedTour);
    }

    @Override
    public void deleteTour(Long tourId) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        if (tourBookingRepository.existsByTourId(tourId)) {
            throw new ResourceCanNotBeDeletedException("Tour has been booked and cannot be deleted");
        }

        if (tour.getTourTimes() != null) {
            for (TourTime tourTime : tour.getTourTimes()) {
                tourTimeRepository.deleteById(tourTime.getId());
            }
        }

        if (tour.getTourLocations() != null) {
            for (TourLocation tourLocation : tour.getTourLocations()) {
                tourLocationRepository.deleteById(tourLocation.getId());
            }
        }

        tourRepository.deleteById(tourId);
    }

    @Override
    public PageResponseDto getAllTours(int page, int limit, String search, String date, String status, Double startPrice, Double endPrice, String review, String rating, String depart, String startDate, Boolean completed) {
        Specification<Tour> spec = (root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            if (search != null && !search.isEmpty()) {
                Predicate namePredicate = cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%");
                predicate = cb.or(namePredicate);
            }

            if (date != null && !date.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.join("schedules").get("date"), date));
            }

            if (status != null && !status.isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("activeStatus"), ActiveStatus.valueOf(status.toUpperCase())));
            }

            if (startPrice != null && endPrice != null) {
                predicate = cb.and(predicate, cb.between(root.get("priceAdult"), startPrice, endPrice));
            }

            if (review != null && !review.isEmpty()) {
                double reviewValue = Double.parseDouble(review);
                double upperReviewValue = reviewValue + 0.9;
                Predicate ratingPredicate = cb.between(root.get("rating").as(Double.class), reviewValue, upperReviewValue);
                predicate = cb.and(predicate, ratingPredicate);
            }

            if (depart != null && !depart.isEmpty()) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("depart")), "%" + depart.toLowerCase() + "%"));
            }

            if (startDate != null && !startDate.isEmpty()) {
                predicate = cb.and(predicate, cb.like(root.join("tourTimes").get("startDate"), "%" + startDate.toLowerCase() + "%"));
            }

            if (completed != null) {
                LocalDateTime now = LocalDateTime.now();

                Subquery<Long> subquery = query.subquery(Long.class);
                Root<TourTime> tourTimeRoot = subquery.from(TourTime.class);

                Expression<LocalDateTime> endDateExpr = cb.function(
                        "STR_TO_DATE",
                        LocalDateTime.class,
                        tourTimeRoot.get("endDate"),
                        cb.literal("%H:%i:%s - %d/%m/%Y")
                );

                Expression<LocalDateTime> startDateExpr = cb.function(
                        "STR_TO_DATE",
                        LocalDateTime.class,
                        tourTimeRoot.get("startDate"),
                        cb.literal("%H:%i:%s - %d/%m/%Y")
                );

                Predicate endDatePredicate;
                if (completed) {
                    endDatePredicate = cb.lessThan(endDateExpr, now);
                } else {
                    endDatePredicate = cb.greaterThan(startDateExpr, now);
                }

                subquery.select(tourTimeRoot.get("tour").get("id")).where(endDatePredicate);
                predicate = cb.and(predicate, root.get("id").in(subquery));
            }

            return predicate;
        };

        Sort sort = Sort.unsorted();
        if ("increment".equalsIgnoreCase(rating)) {
            sort = Sort.by("rating").descending();
        } else if ("decrement".equalsIgnoreCase(rating)) {
            sort = Sort.by("rating").ascending();
        }

        Pageable pageable = PageRequest.of(page - 1, limit, sort);
        Page<Tour> tourPage = tourRepository.findAll(spec, pageable);
        long totalTours = tourPage.getTotalElements();
        List<Tour> tours = tourPage.getContent();

        if (tours.isEmpty()) {
            throw new ResourceNotFoundException("No tours found");
        }

        List<GetAllToursResponseDto> responseDtoList = new ArrayList<>();
        for (Tour tour : tours) {
            GetAllToursResponseDto responseDto = new GetAllToursResponseDto();
            responseDto.setId(tour.getId());
            responseDto.setCode(tour.getCode());
            responseDto.setName(tour.getName());
            responseDto.setDescription(tour.getDescription());
            responseDto.setRating(tour.getRating());
            responseDto.setNumberOfRating(tour.getNumberOfRating());
            responseDto.setPriceAdult(tour.getPriceAdult());
            responseDto.setPriceChild(tour.getPriceChild());
            responseDto.setPriceBaby(tour.getPriceBaby());
            responseDto.setDiscount(tour.getDiscount());
            responseDto.setDepart(tour.getDepart());
            responseDto.setAdults(tour.getAdults());
            responseDto.setChild(tour.getChildren());
            responseDto.setBaby(tour.getBaby());
            responseDto.setThumbnail(tour.getThumbnail());
            responseDto.setPanorama360Url(tour.getPanorama360Url());
            responseDto.setPanorama360Enabled(Boolean.TRUE.equals(tour.getPanorama360Enabled()));
            responseDto.setPanorama360UpdatedAt(tour.getPanorama360UpdatedAt());
            responseDto.setBookedStatus(tour.getBookedStatus().toString());
            responseDto.setActiveStatus(tour.getActiveStatus().toString());
            responseDto.setCreatedAt(tour.getCreatedAt());
            responseDto.setUpdateAt(tour.getUpdatedAt());
            responseDto.setQuantityCustomerBooking(tour.getQuantityCustomerBooking());

            List<GetATourTimeResponseDto> tourTimeResponseDtos = new ArrayList<>();
            if (tour.getTourTimes() != null) {
                for (TourTime tourTime : tour.getTourTimes()) {
                    GetATourTimeResponseDto tourTimeResponseDto = new GetATourTimeResponseDto();
                    tourTimeResponseDto.setId(tourTime.getId());
                    tourTimeResponseDto.setStartDate(tourTime.getStartDate());
                    tourTimeResponseDto.setEndDate(tourTime.getEndDate());
                    tourTimeResponseDtos.add(tourTimeResponseDto);
                }
            }
            responseDto.setTourTimes(tourTimeResponseDtos);

            List<GetATourLocationResponseDto> tourLocationResponseDtos = new ArrayList<>();
            if (tour.getTourLocations() != null) {
                for (TourLocation tourLocation : tour.getTourLocations()) {
                    GetATourLocationResponseDto tourLocationResponseDto = new GetATourLocationResponseDto();
                    tourLocationResponseDto.setId(tourLocation.getId());
                    tourLocationResponseDto.setStartPoint(tourLocation.getStartPoint());
                    tourLocationResponseDto.setEndPoint(tourLocation.getEndPoint());
                    tourLocationResponseDtos.add(tourLocationResponseDto);
                }
            }
            responseDto.setTourLocations(tourLocationResponseDtos);
            responseDtoList.add(responseDto);
        }

        int skip = (page - 1) * limit;

        PageResponseDto<GetAllToursResponseDto> pageResponseDto = new PageResponseDto<>();
        pageResponseDto.setData(responseDtoList);
        pageResponseDto.setPage(page);
        pageResponseDto.setLimit(limit);
        pageResponseDto.setSkip(skip);
        pageResponseDto.setTotals(totalTours);

        return pageResponseDto;
    }

    @Override
    public GetTourByIdResponseDto getTourById(Long tourId) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        return mapTourByIdResponse(tour);
    }

    @Override
    public TourPanoramaUploadResponseDto uploadPanorama360(MultipartFile panorama360) {
        validatePanoramaImage(panorama360);

        TourPanoramaUploadResponseDto responseDto = new TourPanoramaUploadResponseDto();
        responseDto.setPanorama360Url(cloudinaryService.uploadAndGetUrl(panorama360));
        responseDto.setPanorama360Enabled(true);
        responseDto.setPanorama360UpdatedAt(LocalDateTime.now());
        return responseDto;
    }

    @Override
    public GetTourByIdResponseDto updateTourPanorama360(Long tourId, UpdateTourPanoramaRequestDto requestDto) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        if (requestDto.getPanorama360Url() == null || requestDto.getPanorama360Url().isBlank()) {
            throw new IllegalArgumentException("Panorama 360 URL is required");
        }

        applyPanoramaFields(tour, requestDto.getPanorama360Url());
        tour.setUpdatedAt(LocalDateTime.now());

        return mapTourByIdResponse(tourRepository.save(tour));
    }

    @Override
    public GetTourByIdResponseDto removeTourPanorama360(Long tourId) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        clearPanoramaFields(tour);
        tour.setUpdatedAt(LocalDateTime.now());

        return mapTourByIdResponse(tourRepository.save(tour));
    }

    private CreateTourResponseDto mapCreateTourResponse(Tour tour) {
        CreateTourResponseDto responseDto = new CreateTourResponseDto();
        responseDto.setId(tour.getId());
        responseDto.setCode(tour.getCode());
        responseDto.setName(tour.getName());
        responseDto.setDescription(tour.getDescription());
        responseDto.setDepart(tour.getDepart());
        responseDto.setAdults(tour.getAdults());
        responseDto.setChildren(tour.getChildren());
        responseDto.setBaby(tour.getBaby());
        responseDto.setRating(tour.getRating());
        responseDto.setNumberOfRating(tour.getNumberOfRating());
        responseDto.setPriceAdult(tour.getPriceAdult());
        responseDto.setPriceChild(tour.getPriceChild());
        responseDto.setPriceBaby(tour.getPriceBaby());
        responseDto.setDiscount(tour.getDiscount());
        responseDto.setThumbnail(tour.getThumbnail());
        responseDto.setPanorama360Url(tour.getPanorama360Url());
        responseDto.setPanorama360Enabled(Boolean.TRUE.equals(tour.getPanorama360Enabled()));
        responseDto.setPanorama360UpdatedAt(tour.getPanorama360UpdatedAt());
        responseDto.setBookedStatus(tour.getBookedStatus().toString());
        responseDto.setActiveStatus(tour.getActiveStatus().toString());
        responseDto.setCreatedAt(tour.getCreatedAt());
        return responseDto;
    }

    private UpdateTourResponseDto mapUpdateTourResponse(Tour tour) {
        UpdateTourResponseDto responseDto = new UpdateTourResponseDto();
        responseDto.setId(tour.getId());
        responseDto.setName(tour.getName());
        responseDto.setDescription(tour.getDescription());
        responseDto.setDepart(tour.getDepart());
        responseDto.setRating(tour.getRating());
        responseDto.setNumberOfRating(tour.getNumberOfRating());
        responseDto.setPriceAdult(tour.getPriceAdult());
        responseDto.setPriceChild(tour.getPriceChild());
        responseDto.setPriceBaby(tour.getPriceBaby());
        responseDto.setDiscount(tour.getDiscount());
        responseDto.setAdults(tour.getAdults());
        responseDto.setChildren(tour.getChildren());
        responseDto.setBaby(tour.getBaby());
        responseDto.setBookedStatus(tour.getBookedStatus().toString());
        responseDto.setActiveStatus(tour.getActiveStatus().toString());
        responseDto.setThumbnail(tour.getThumbnail());
        responseDto.setPanorama360Url(tour.getPanorama360Url());
        responseDto.setPanorama360Enabled(Boolean.TRUE.equals(tour.getPanorama360Enabled()));
        responseDto.setPanorama360UpdatedAt(tour.getPanorama360UpdatedAt());
        return responseDto;
    }

    private GetTourByIdResponseDto mapTourByIdResponse(Tour tour) {
        GetTourByIdResponseDto responseDto = new GetTourByIdResponseDto();
        responseDto.setId(tour.getId());
        responseDto.setCode(tour.getCode());
        responseDto.setName(tour.getName());
        responseDto.setDescription(tour.getDescription());
        responseDto.setDetail(tour.getDetail());
        responseDto.setDepart(tour.getDepart());
        responseDto.setPriceAdult(tour.getPriceAdult());
        responseDto.setPriceChild(tour.getPriceChild());
        responseDto.setPriceBaby(tour.getPriceBaby());
        responseDto.setDiscount(tour.getDiscount());
        responseDto.setThumbnail(tour.getThumbnail());
        responseDto.setPanorama360Url(tour.getPanorama360Url());
        responseDto.setPanorama360Enabled(Boolean.TRUE.equals(tour.getPanorama360Enabled()));
        responseDto.setPanorama360UpdatedAt(tour.getPanorama360UpdatedAt());
        responseDto.setRating(tour.getRating());
        responseDto.setNumberOfRating(tour.getNumberOfRating());
        responseDto.setAdults(tour.getAdults());
        responseDto.setChildren(tour.getChildren());
        responseDto.setBaby(tour.getBaby());
        responseDto.setBookedStatus(tour.getBookedStatus().toString());
        responseDto.setActiveStatus(tour.getActiveStatus().toString());
        responseDto.setCreatedAt(tour.getCreatedAt());
        responseDto.setUpdatedAt(tour.getUpdatedAt());
        responseDto.setQuantityCustomerBooking(tour.getQuantityCustomerBooking());

        List<GetATourTimeResponseDto> tourTimeResponseDtos = new ArrayList<>();
        if (tour.getTourTimes() != null) {
            for (TourTime tourTime : tour.getTourTimes()) {
                GetATourTimeResponseDto tourTimeResponseDto = new GetATourTimeResponseDto();
                tourTimeResponseDto.setId(tourTime.getId());
                tourTimeResponseDto.setStartDate(tourTime.getStartDate());
                tourTimeResponseDto.setEndDate(tourTime.getEndDate());
                tourTimeResponseDtos.add(tourTimeResponseDto);
            }
        }
        tourTimeResponseDtos.sort(Comparator.comparing(GetATourTimeResponseDto::getId));
        responseDto.setTourTimes(tourTimeResponseDtos);

        List<GetATourLocationResponseDto> tourLocationResponseDtos = new ArrayList<>();
        if (tour.getTourLocations() != null) {
            for (TourLocation tourLocation : tour.getTourLocations()) {
                GetATourLocationResponseDto tourLocationResponseDto = new GetATourLocationResponseDto();
                tourLocationResponseDto.setId(tourLocation.getId());
                tourLocationResponseDto.setStartPoint(tourLocation.getStartPoint());
                tourLocationResponseDto.setEndPoint(tourLocation.getEndPoint());
                tourLocationResponseDto.setCoordinatesStartPoint(tourLocation.getCoordinatesStartPoint());
                tourLocationResponseDto.setCoordinatesEndPoint(tourLocation.getCoordinatesEndPoint());
                tourLocationResponseDtos.add(tourLocationResponseDto);
            }
        }
        tourLocationResponseDtos.sort(Comparator.comparing(GetATourLocationResponseDto::getId));
        responseDto.setTourLocations(tourLocationResponseDtos);

        return responseDto;
    }

    private void applyPanoramaFields(Tour tour, String panorama360Url) {
        if (panorama360Url == null || panorama360Url.isBlank()) {
            clearPanoramaFields(tour);
            return;
        }

        tour.setPanorama360Url(panorama360Url);
        tour.setPanorama360Enabled(true);
        tour.setPanorama360UpdatedAt(LocalDateTime.now());
    }

    private void clearPanoramaFields(Tour tour) {
        tour.setPanorama360Url(null);
        tour.setPanorama360Enabled(false);
        tour.setPanorama360UpdatedAt(null);
    }

    private void validatePanoramaImage(MultipartFile panorama360) {
        if (panorama360 == null || panorama360.isEmpty()) {
            throw new IllegalArgumentException("Panorama 360 image is required");
        }

        if (panorama360.getSize() > MAX_PANORAMA_SIZE_BYTES) {
            throw new IllegalArgumentException("Panorama 360 image must be 20MB or smaller");
        }

        String contentType = panorama360.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Panorama 360 file must be an image");
        }

        try {
            BufferedImage image = ImageIO.read(panorama360.getInputStream());
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                throw new IllegalArgumentException("Panorama 360 image is invalid");
            }

            double ratio = (double) image.getWidth() / (double) image.getHeight();
            if (ratio < MIN_PANORAMA_RATIO || ratio > MAX_PANORAMA_RATIO) {
                throw new IllegalArgumentException("Panorama 360 image should have panorama ratio close to 2:1");
            }
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Panorama 360 image is invalid");
        }
    }
}
