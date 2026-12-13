package com.library.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.library.entity.Reservation;
import com.library.entity.ReservationStatus;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByReservationStatus(
            ReservationStatus reservationStatus);

    List<Reservation> findByMemberMemberId(Long memberId);

    boolean existsByMemberMemberIdAndBookBookIdAndReservationStatus(
            Long memberId,
            Long bookId,
            ReservationStatus reservationStatus);
}