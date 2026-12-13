package com.library.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.library.entity.Reservation;
import com.library.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "http://localhost:4200")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Reservation> getAllReservations() {
        return service.getAllReservations();
    }

    @GetMapping("/{id}")
    public Reservation getReservationById(
            @PathVariable Long id) {
        return service.getReservationById(id);
    }

    @GetMapping("/active")
    public List<Reservation> getActiveReservations() {
        return service.getActiveReservations();
    }

    @GetMapping("/member/{memberId}")
    public List<Reservation> getReservationsByMember(
            @PathVariable Long memberId) {
        return service.getReservationsByMember(memberId);
    }

    @PostMapping("/member/{memberId}/book/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation createReservation(
            @PathVariable Long memberId,
            @PathVariable Long bookId) {
        return service.createReservation(memberId, bookId);
    }

    @PutMapping("/{id}/cancel")
    public Reservation cancelReservation(
            @PathVariable Long id) {
        return service.cancelReservation(id);
    }
}
