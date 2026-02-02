package com.tourguidesystem.LANKA.VISIT.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "trip_plans")
public class TripPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private UserAccount user;

    @NotNull
    private Integer numberOfPeople;

    @NotNull
    @Future
    private LocalDate startDate;

    @NotNull
    @Future
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING_APPROVAL;

    @Size(max = 500)
    private String planName;

    @Size(max = 2000)
    private String description;

    @Size(max = 1000)
    private String rejectionMessage;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "trip_plan_places",
        joinColumns = @JoinColumn(name = "trip_plan_id"),
        inverseJoinColumns = @JoinColumn(name = "place_id")
    )
    private List<Place> selectedPlaces;

    public enum Status { PENDING_APPROVAL, APPROVED, REJECTED }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }
    public Integer getNumberOfPeople() { return numberOfPeople; }
    public void setNumberOfPeople(Integer numberOfPeople) { this.numberOfPeople = numberOfPeople; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRejectionMessage() { return rejectionMessage; }
    public void setRejectionMessage(String rejectionMessage) { this.rejectionMessage = rejectionMessage; }
    public List<Place> getSelectedPlaces() { return selectedPlaces; }
    public void setSelectedPlaces(List<Place> selectedPlaces) { this.selectedPlaces = selectedPlaces; }
}


