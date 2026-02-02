package com.tourguidesystem.LANKA.VISIT.controller;

import com.tourguidesystem.LANKA.VISIT.model.*;
import com.tourguidesystem.LANKA.VISIT.repository.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.tourguidesystem.LANKA.VISIT.service.UserAccountService;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final PlaceRepository placeRepository;
    private final GuideRepository guideRepository;
    private final AccommodationRepository accommodationRepository;
    private final UserAccountRepository userRepository;
    private final BookingRepository bookingRepository;
    private final TripPlanRepository tripPlanRepository;
    private final ReviewRepository reviewRepository;

    private final UserAccountService userAccountService;

    public AdminController(PlaceRepository placeRepository,
                           GuideRepository guideRepository,
                           AccommodationRepository accommodationRepository,
                           UserAccountRepository userRepository,
                           BookingRepository bookingRepository,
                           TripPlanRepository tripPlanRepository,
                           ReviewRepository reviewRepository,
                           UserAccountService userAccountService) {
        this.placeRepository = placeRepository;
        this.guideRepository = guideRepository;
        this.accommodationRepository = accommodationRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.tripPlanRepository = tripPlanRepository;
        this.reviewRepository = reviewRepository;
        this.userAccountService = userAccountService;
    }

    @GetMapping
    public String dashboard() { return "admin/index"; }

    // Places CRUD (create only minimal)
    @GetMapping("/places")
    public String managePlaces(Model model) {
        model.addAttribute("places", placeRepository.findAll());
        return "admin/places";
    }

    @GetMapping("/places/new")
    public String newPlaceForm(Model model) {
        model.addAttribute("place", new Place());
        return "admin/place-new";
    }

    @PostMapping("/places")
    public String createPlace(@Valid @ModelAttribute Place place, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("places", placeRepository.findAll());
            return "admin/places";
        }
        placeRepository.save(place);
        return "redirect:/admin/places?success=Place%20added";
    }

    @PostMapping("/places/{id}/delete")
    @Transactional
    public String deletePlace(@PathVariable Long id, Model model) {
        // First delete all associated bookings, then delete the place
        try {
            bookingRepository.deleteAllByPlaceId(id);
            placeRepository.deleteById(id);
            return "redirect:/admin/places?success=Place%20deleted";
        } catch (Exception e) {
            return "redirect:/admin/places?error=Error%20deleting%20place";
        }
    }

    @GetMapping("/places/{id}/edit")
    public String editPlaceForm(@PathVariable Long id, Model model) {
        Place place = placeRepository.findById(id).orElse(null);
        if (place == null) {
            return "redirect:/admin/places?error=Place%20not%20found";
        }
        model.addAttribute("place", place);
        return "admin/place-edit";
    }

    @PostMapping("/places/{id}/edit")
    public String updatePlace(@PathVariable Long id, @Valid @ModelAttribute Place form, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/place-edit";
        }
        return placeRepository.findById(id).map(place -> {
            place.setName(form.getName());
            place.setLocation(form.getLocation());
            place.setDistrict(form.getDistrict());
            place.setType(form.getType());
            place.setRating(form.getRating());
            place.setTimings(form.getTimings());
            place.setPrice(form.getPrice());
            place.setDescription(form.getDescription());
            place.setHighlights(form.getHighlights());
            place.setImageUrl(form.getImageUrl());
            placeRepository.save(place);
            return "redirect:/admin/places?success=Place%20updated";
        }).orElse("redirect:/admin/places?error=Place%20not%20found");
    }

    // Guides
    @GetMapping("/guides")
    public String manageGuides(Model model) {
        java.util.List<Guide> allGuides = guideRepository.findAll();
        System.out.println("Total guides found: " + allGuides.size());
        for (Guide guide : allGuides) {
            System.out.println("Guide: " + guide.getName() + " (ID: " + guide.getId() + ")");
        }
        model.addAttribute("guides", allGuides);
        model.addAttribute("guide", new Guide());
        return "admin/guides";
    }
    
    @GetMapping("/guides/debug")
    @ResponseBody
    public String debugGuides() {
        java.util.List<Guide> allGuides = guideRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("Total guides: ").append(allGuides.size()).append("\n");
        for (Guide guide : allGuides) {
            sb.append("Guide: ").append(guide.getName()).append(" (ID: ").append(guide.getId()).append(")\n");
        }
        return sb.toString();
    }

    @PostMapping("/guides")
    public String createGuide(@Valid @ModelAttribute Guide guide, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("guides", guideRepository.findAll());
            return "admin/guides";
        }
        guideRepository.save(guide);
        return "redirect:/admin/guides?success=Guide%20added";
    }

    @PostMapping("/guides/{id}/delete")
    @Transactional
    public String deleteGuide(@PathVariable Long id, Model model) {
        try {
            System.out.println("Attempting to delete guide with ID: " + id);
            
            // Check if guide exists
            if (!guideRepository.existsById(id)) {
                System.out.println("Guide with ID " + id + " not found");
                return "redirect:/admin/guides?error=Guide%20not%20found";
            }
            
            // prevent deletion if any bookings reference this guide
            long bookingCount = bookingRepository.countByGuideId(id);
            System.out.println("Found " + bookingCount + " bookings for guide ID: " + id);
            
            if (bookingCount > 0) {
                model.addAttribute("guides", guideRepository.findAll());
                model.addAttribute("guide", new Guide());
                model.addAttribute("deleteError", "Cannot delete guide: existing bookings reference this guide.");
                return "admin/guides";
            }
            
            guideRepository.deleteById(id);
            System.out.println("Successfully deleted guide with ID: " + id);
            return "redirect:/admin/guides?success=Guide%20deleted";
        } catch (Exception e) {
            System.err.println("Error deleting guide with ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return "redirect:/admin/guides?error=Error%20deleting%20guide";
        }
    }

    @GetMapping("/guides/{id}/edit")
    public String editGuideForm(@PathVariable Long id, Model model) {
        Guide g = guideRepository.findById(id).orElse(null);
        if (g == null) return "redirect:/admin/guides";
        model.addAttribute("guide", g);
        return "admin/guide-edit";
    }

    @PostMapping("/guides/{id}/edit")
    public String updateGuide(@PathVariable Long id, @Valid @ModelAttribute Guide form, BindingResult result) {
        if (result.hasErrors()) return "admin/guide-edit";
        return guideRepository.findById(id).map(g -> {
            g.setName(form.getName());
            g.setBio(form.getBio());
            g.setPhone(form.getPhone());
            g.setExpertise(form.getExpertise());
            g.setRating(form.getRating());
            g.setReviewCount(form.getReviewCount());
            g.setHourlyRate(form.getHourlyRate());
            g.setBaseLocation(form.getBaseLocation());
            g.setLanguages(form.getLanguages());
            g.setImageUrl(form.getImageUrl());
            guideRepository.save(g);
            return "redirect:/admin/guides";
        }).orElse("redirect:/admin/guides");
    }

    // Accommodations
    @GetMapping("/accommodations")
    public String manageAccommodations(Model model) {
        model.addAttribute("accommodations", accommodationRepository.findAll());
        model.addAttribute("accommodation", new Accommodation());
        return "admin/accommodations";
    }

    @PostMapping("/accommodations")
    public String createAccommodation(@Valid @ModelAttribute Accommodation accommodation, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("accommodations", accommodationRepository.findAll());
            return "admin/accommodations";
        }
        
        try {
            accommodationRepository.save(accommodation);
            return "redirect:/admin/accommodations?success=Accommodation%20added%20successfully";
        } catch (Exception e) {
            model.addAttribute("accommodations", accommodationRepository.findAll());
            model.addAttribute("error", "Failed to add accommodation: " + e.getMessage());
            return "admin/accommodations";
        }
    }

    @GetMapping("/accommodations/{id}/edit")
    public String editAccommodation(@PathVariable Long id, Model model) {
        System.out.println("Editing accommodation with ID: " + id);
        Accommodation accommodation = accommodationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Accommodation not found"));
        System.out.println("Found accommodation: " + accommodation.getName() + ", URL: " + accommodation.getImageUrl());
        model.addAttribute("accommodation", accommodation);
        model.addAttribute("accommodations", accommodationRepository.findAll());
        return "admin/accommodations";
    }

    @PostMapping("/accommodations/{id}/update")
    public String updateAccommodation(@PathVariable Long id, @Valid @ModelAttribute Accommodation accommodation, 
                                     BindingResult result, Model model) {
        System.out.println("Updating accommodation with ID: " + id);
        System.out.println("Accommodation data: " + accommodation.getName() + ", URL: " + accommodation.getImageUrl());
        
        if (result.hasErrors()) {
            System.out.println("Validation errors: " + result.getAllErrors());
            model.addAttribute("accommodations", accommodationRepository.findAll());
            return "admin/accommodations";
        }
        
        try {
            // Ensure the ID is set correctly
            accommodation.setId(id);
            System.out.println("Saving accommodation with ID: " + accommodation.getId());
            accommodationRepository.save(accommodation);
            System.out.println("Accommodation updated successfully");
            return "redirect:/admin/accommodations?success=Accommodation%20updated%20successfully";
        } catch (Exception e) {
            System.err.println("Error updating accommodation: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("accommodations", accommodationRepository.findAll());
            model.addAttribute("error", "Failed to update accommodation: " + e.getMessage());
            return "admin/accommodations";
        }
    }

    @PostMapping("/accommodations/{id}/delete")
    public String deleteAccommodation(@PathVariable Long id) {
        try {
            accommodationRepository.deleteById(id);
            return "redirect:/admin/accommodations?success=Accommodation%20deleted%20successfully";
        } catch (Exception e) {
            return "redirect:/admin/accommodations?error=Failed%20to%20delete%20accommodation";
        }
    }

    // Users and admins
    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }

    @PostMapping("/users/create")
    public String createUserFromAdmin(@RequestParam String fullName,
                                      @RequestParam String email,
                                      @RequestParam String password,
                                      @RequestParam String roleName) {
        userAccountService.createUserWithRole(fullName, email, password, roleName);
        return "redirect:/admin/users?success=User%20created";
    }

    @PostMapping("/users/{id}/delete")
    @Transactional
    public String deleteUser(@PathVariable Long id) {
        try {
            // Check if user exists
            if (!userRepository.existsById(id)) {
                return "redirect:/admin/users?error=User%20not%20found";
            }
            
            // Delete all related data first (cascading delete)
            // Delete user's bookings
            int deletedBookings = bookingRepository.deleteAllByUserId(id);
            System.out.println("Deleted " + deletedBookings + " bookings for user ID: " + id);
            
            // Delete user's reviews
            int deletedReviews = reviewRepository.deleteAllByUserId(id);
            System.out.println("Deleted " + deletedReviews + " reviews for user ID: " + id);
            
            // Delete user's trip plans
            int deletedTripPlans = tripPlanRepository.deleteAllByUserId(id);
            System.out.println("Deleted " + deletedTripPlans + " trip plans for user ID: " + id);
            
            // Finally delete the user
            userRepository.deleteById(id);
            System.out.println("Successfully deleted user with ID: " + id);
            
            return "redirect:/admin/users?success=User%20and%20all%20related%20data%20deleted";
        } catch (Exception e) {
            System.err.println("Error deleting user with ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return "redirect:/admin/users?error=Error%20deleting%20user";
        }
    }

    // Approvals
    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/approve")
    public String approveBooking(@PathVariable Long id) {
        bookingRepository.findById(id).ifPresent(b -> { b.setStatus(Booking.Status.APPROVED); bookingRepository.save(b); });
        return "redirect:/admin/bookings?success=Booking%20approved";
    }

    @PostMapping("/bookings/{id}/reject")
    public String rejectBooking(@PathVariable Long id) {
        bookingRepository.findById(id).ifPresent(b -> { b.setStatus(Booking.Status.REJECTED); bookingRepository.save(b); });
        return "redirect:/admin/bookings?success=Booking%20rejected";
    }

    @GetMapping("/trip-plans")
    public String tripPlans(Model model) {
        List<TripPlan> allTripPlans = tripPlanRepository.findAll();
        System.out.println("Loading " + allTripPlans.size() + " trip plans for admin");
        model.addAttribute("tripPlans", allTripPlans);
        return "admin/trip-plans";
    }

    @PostMapping("/trip-plans/{id}/approve")
    public String approveTripPlan(@PathVariable Long id) {
        tripPlanRepository.findById(id).ifPresent(tp -> { 
            tp.setStatus(TripPlan.Status.APPROVED); 
            tp.setRejectionMessage(null); // Clear any previous rejection message
            tripPlanRepository.save(tp); 
        });
        return "redirect:/admin/trip-plans?success=Trip%20plan%20approved";
    }

    // Reviews manage
    @GetMapping("/reviews")
    public String reviews(Model model) {
        model.addAttribute("reviews", reviewRepository.findAll());
        return "admin/reviews";
    }

    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable Long id) {
        reviewRepository.deleteById(id);
        return "redirect:/admin/reviews?success=Review%20deleted";
    }

    @PostMapping("/reviews/{id}/respond")
    public String respondReview(@PathVariable Long id, @RequestParam String response) {
        reviewRepository.findById(id).ifPresent(r -> { r.setAdminResponse(response); reviewRepository.save(r); });
        return "redirect:/admin/reviews?success=Response%20saved";
    }



    @PostMapping("/trip-plans/{id}/reject")
    public String rejectTripPlan(@PathVariable Long id, @RequestParam String rejectionMessage) {
        if (rejectionMessage == null || rejectionMessage.trim().isEmpty()) {
            return "redirect:/admin/trip-plans?error=Rejection%20message%20is%20required";
        }
        
        tripPlanRepository.findById(id).ifPresent(plan -> {
            plan.setStatus(TripPlan.Status.REJECTED);
            plan.setRejectionMessage(rejectionMessage.trim());
            tripPlanRepository.save(plan);
            System.out.println("Rejected trip plan: " + plan.getPlanName() + " with message: " + rejectionMessage);
        });
        return "redirect:/admin/trip-plans?success=Trip%20plan%20rejected";
    }
}


