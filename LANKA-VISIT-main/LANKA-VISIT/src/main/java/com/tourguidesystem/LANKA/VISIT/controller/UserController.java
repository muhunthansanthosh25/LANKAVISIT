package com.tourguidesystem.LANKA.VISIT.controller;

import com.tourguidesystem.LANKA.VISIT.model.*;
import com.tourguidesystem.LANKA.VISIT.repository.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    private final PlaceRepository placeRepository;
    private final GuideRepository guideRepository;
    private final AccommodationRepository accommodationRepository;
    private final TripPlanRepository tripPlanRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final UserAccountRepository userAccountRepository;
    private final com.tourguidesystem.LANKA.VISIT.service.BookingService bookingService;

    public UserController(PlaceRepository placeRepository, GuideRepository guideRepository,
                          AccommodationRepository accommodationRepository, TripPlanRepository tripPlanRepository,
                          BookingRepository bookingRepository, ReviewRepository reviewRepository,
                          UserAccountRepository userAccountRepository, com.tourguidesystem.LANKA.VISIT.service.BookingService bookingService) {
        this.placeRepository = placeRepository;
        this.guideRepository = guideRepository;
        this.accommodationRepository = accommodationRepository;
        this.tripPlanRepository = tripPlanRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.userAccountRepository = userAccountRepository;
        this.bookingService = bookingService;
    }

    @GetMapping("/places")
    public String listPlaces(@RequestParam(value = "district", required = false) String district,
                            @RequestParam(value = "type", required = false) String type,
                            Model model) {
        java.util.List<Place> all = placeRepository.findAll();
        java.util.stream.Stream<Place> stream = all.stream();
        if (district != null && !district.isBlank() && !"ALL".equalsIgnoreCase(district)) {
            stream = stream.filter(p -> p.getDistrict() != null && p.getDistrict().equalsIgnoreCase(district));
        }
        if (type != null && !type.isBlank() && !"ALL".equalsIgnoreCase(type)) {
            stream = stream.filter(p -> p.getType() != null && p.getType().equalsIgnoreCase(type));
        }
        java.util.List<Place> filtered = stream.toList();
        // distinct option lists
        java.util.List<String> districts = all.stream().map(Place::getDistrict).filter(java.util.Objects::nonNull)
                .map(String::trim).filter(s -> !s.isEmpty()).distinct().sorted().toList();
        java.util.List<String> types = all.stream().map(Place::getType).filter(java.util.Objects::nonNull)
                .map(String::trim).filter(s -> !s.isEmpty()).distinct().sorted().toList();
        model.addAttribute("selectedDistrict", district == null ? "ALL" : district);
        model.addAttribute("selectedType", type == null ? "ALL" : type);
        model.addAttribute("districts", districts);
        model.addAttribute("types", types);
        model.addAttribute("places", filtered);
        return "user/places";
    }

    @GetMapping("/guides")
    public String listGuides(Model model) {
        model.addAttribute("guides", guideRepository.findAll());
        return "user/guides";
    }

    @GetMapping("/accommodations")
    public String listAccommodations(Model model) {
        model.addAttribute("accommodations", accommodationRepository.findAll());
        return "user/accommodations";
    }

    @GetMapping("/map")
    public String viewMap(Model model) {
        model.addAttribute("places", placeRepository.findAll());
        return "user/map";
    }

    @GetMapping("/trip-plans/new")
    public String newTripPlan(Model model) {
        model.addAttribute("tripPlan", new TripPlan());
        
        // Get all places from database
        List<Place> allPlaces = placeRepository.findAll();
        System.out.println("Loading trip planner with " + allPlaces.size() + " places");
        for (Place place : allPlaces) {
            System.out.println("Place: " + place.getName() + " (ID: " + place.getId() + ")");
        }
        model.addAttribute("places", allPlaces);
        
        // Get unique districts and types for filters
        List<String> districts = allPlaces.stream()
                .map(Place::getDistrict)
                .filter(district -> district != null && !district.trim().isEmpty())
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
        
        List<String> types = allPlaces.stream()
                .map(Place::getType)
                .filter(type -> type != null && !type.trim().isEmpty())
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
        
        model.addAttribute("districts", districts);
        model.addAttribute("types", types);
        
        return "user/trip-plan-form";
    }

    @PostMapping("/trip-plans")
    public String createTripPlan(@Valid @ModelAttribute TripPlan tripPlan, 
                                @RequestParam(value = "selectedPlaceIds", required = false) String selectedPlaceIdsJson,
                                BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            // Reload the form with places data
            List<Place> allPlaces = placeRepository.findAll();
            model.addAttribute("places", allPlaces);
            
            List<String> districts = allPlaces.stream()
                    .map(Place::getDistrict)
                    .filter(district -> district != null && !district.trim().isEmpty())
                    .distinct()
                    .sorted()
                    .collect(java.util.stream.Collectors.toList());
            
            List<String> types = allPlaces.stream()
                    .map(Place::getType)
                    .filter(type -> type != null && !type.trim().isEmpty())
                    .distinct()
                    .sorted()
                    .collect(java.util.stream.Collectors.toList());
            
            model.addAttribute("districts", districts);
            model.addAttribute("types", types);
            return "user/trip-plan-form";
        }
        
        if (tripPlan.getEndDate().isBefore(tripPlan.getStartDate())) {
            bindingResult.rejectValue("endDate", "invalid", "End date must be after start date");
            return "user/trip-plan-form";
        }
        
        // attach current user to the trip plan
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            userAccountRepository.findByEmail(email).ifPresent(tripPlan::setUser);
        }
        
        // Handle selected places
        if (selectedPlaceIdsJson != null && !selectedPlaceIdsJson.trim().isEmpty()) {
            try {
                // Parse the JSON array of place IDs
                java.util.List<Long> placeIds = java.util.Arrays.asList(
                    java.util.Arrays.stream(selectedPlaceIdsJson.replaceAll("[\\[\\]\"]", "").split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Long::parseLong)
                        .toArray(Long[]::new)
                );
                
                // Fetch the places and set them
                List<Place> selectedPlaces = placeRepository.findAllById(placeIds);
                tripPlan.setSelectedPlaces(selectedPlaces);
                
                System.out.println("Trip plan created with " + selectedPlaces.size() + " places");
            } catch (Exception e) {
                System.err.println("Error parsing selected places: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Set default plan name if not provided
        if (tripPlan.getPlanName() == null || tripPlan.getPlanName().trim().isEmpty()) {
            tripPlan.setPlanName("My Sri Lankan Adventure - " + java.time.LocalDate.now().toString());
        }
        
        tripPlanRepository.save(tripPlan);
        return "redirect:/user/profile?success=Trip%20plan%20created%20successfully";
    }

    @GetMapping("/trip-plans")
    public String viewTripPlans(Model model) {
        // Get current user's trip plans
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            userAccountRepository.findByEmail(email).ifPresent(user -> {
                List<TripPlan> userTripPlans = tripPlanRepository.findByUserOrderByStartDateDesc(user);
                model.addAttribute("tripPlans", userTripPlans);
            });
        }
        return "user/trip-plans";
    }

    @GetMapping("/trip-plans/debug")
    @ResponseBody
    public String debugTripPlanner() {
        List<Place> allPlaces = placeRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("Total places: ").append(allPlaces.size()).append("\n");
        for (Place place : allPlaces) {
            sb.append("Place: ").append(place.getName()).append(" (ID: ").append(place.getId()).append(")\n");
        }
        return sb.toString();
    }

    @GetMapping("/api/places")
    @ResponseBody
    public List<Place> getPlacesJson() {
        List<Place> allPlaces = placeRepository.findAll();
        System.out.println("API returning " + allPlaces.size() + " places");
        return allPlaces;
    }

    @GetMapping("/bookings/new")
    public String newBooking(@RequestParam(value = "placeId", required = false) Long placeId, Model model) {
        Booking booking = new Booking();
        if (placeId != null) {
            placeRepository.findById(placeId).ifPresent(booking::setPlace);
        }
        model.addAttribute("booking", booking);
        model.addAttribute("guides", guideRepository.findAll());
        model.addAttribute("places", placeRepository.findAll());
        return "user/booking-form";
    }

    @PostMapping("/bookings")
    public String createBooking(@ModelAttribute Booking booking, 
                               @RequestParam(required = false) Long guideId,
                               @RequestParam(required = false) Long placeId,
                               BindingResult bindingResult, Model model) {
        // Debug logging
        System.out.println("Booking submission - Guide ID: " + guideId + ", Place ID: " + placeId);
        
        // Convert IDs to objects
        if (guideId != null) {
            guideRepository.findById(guideId).ifPresent(booking::setGuide);
        }
        if (placeId != null) {
            placeRepository.findById(placeId).ifPresent(booking::setPlace);
        }
        
        // Manual validation
        if (booking.getGuide() == null) {
            bindingResult.rejectValue("guide", "required", "Please select a guide");
        }
        if (booking.getPlace() == null) {
            bindingResult.rejectValue("place", "required", "Please select a place");
        }
        if (booking.getDate() == null) {
            bindingResult.rejectValue("date", "required", "Date is required");
        }
        if (booking.getStartTime() == null) {
            bindingResult.rejectValue("startTime", "required", "Start time is required");
        }
        if (booking.getEndTime() == null) {
            bindingResult.rejectValue("endTime", "required", "End time is required");
        }
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("guides", guideRepository.findAll());
            model.addAttribute("places", placeRepository.findAll());
            return "user/booking-form";
        }
        
        // attach current user to the booking
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            bindingResult.reject("auth", "You must be logged in to book a guide");
        } else {
            String email = auth.getName();
            userAccountRepository.findByEmail(email).ifPresent(user -> {
                booking.setUser(user);
                // Automatically set the user name for database storage
                booking.setUserName(user.getFullName() != null ? user.getFullName() : user.getEmail());
            });
            if (booking.getUser() == null) {
                bindingResult.reject("auth", "Unable to resolve current user account");
            }
        }
        if (booking.getDate().isBefore(LocalDate.now())) {
            bindingResult.rejectValue("date", "invalid", "Booking date must be in the future");
        }
        if (booking.getEndTime() != null && booking.getStartTime() != null && !bookingService.isTimeSlotAvailable(booking.getGuide(), booking.getDate(), booking.getStartTime(), booking.getEndTime())) {
            bindingResult.rejectValue("startTime", "overlap", "Guide is already booked in this time slot");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("guides", guideRepository.findAll());
            model.addAttribute("places", placeRepository.findAll());
            return "user/booking-form";
        }
        
        try {
            // Check if user already has an active booking for this date (excluding cancelled bookings)
            if (booking.getUser() != null) {
                boolean hasExistingBooking = bookingRepository.existsByUserAndDateAndStatusNot(booking.getUser(), booking.getDate(), Booking.Status.CANCELLED);
                if (hasExistingBooking) {
                    bindingResult.rejectValue("date", "duplicate", "You already have a booking for this date. Please choose a different date.");
                    model.addAttribute("guides", guideRepository.findAll());
                    model.addAttribute("places", placeRepository.findAll());
                    return "user/booking-form";
                }
            }
            
            Booking savedBooking = bookingRepository.save(booking);
            System.out.println("Booking saved successfully with ID: " + savedBooking.getId());
            return "redirect:/user/profile?success=Booking%20created";
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            System.out.println("Data integrity violation: " + e.getMessage());
            bindingResult.rejectValue("date", "duplicate", "You already have a booking for this date. Please choose a different date.");
            model.addAttribute("guides", guideRepository.findAll());
            model.addAttribute("places", placeRepository.findAll());
            return "user/booking-form";
        }
    }

    @PostMapping("/reviews")
    public String createReview(@Valid @ModelAttribute Review review, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("reviews", reviewRepository.findAll());
            return "user/reviews";
        }
        
        // Set the current user
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            userAccountRepository.findByEmail(email).ifPresent(review::setUser);
        }
        
        reviewRepository.save(review);
        return "redirect:/user/reviews?success";
    }

    @GetMapping("/reviews")
    public String listReviews(Model model) {
        // Show all recent reviews so users can see what other users are saying
        model.addAttribute("reviews", reviewRepository.findAllRecentReviews());
        model.addAttribute("review", new Review());
        return "user/reviews";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/login";
        }
        String email = auth.getName();
        UserAccount user = userAccountRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("bookings", bookingRepository.findByUserOrderByDateDesc(user));
        model.addAttribute("tripPlans", tripPlanRepository.findByUserOrderByStartDateDesc(user));
        model.addAttribute("user", user);
        return "user/profile";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelMyBooking(@PathVariable Long id) {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "redirect:/login";
        }
        String email = auth.getName();
        UserAccount user = userAccountRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        bookingRepository.findById(id).ifPresent(booking -> {
            if (booking.getUser().getId().equals(user.getId())) {
                booking.setStatus(Booking.Status.CANCELLED);
                bookingRepository.save(booking);
            }
        });
        return "redirect:/user/profile?success=Booking%20cancelled";
    }
}
