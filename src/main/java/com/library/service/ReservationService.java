package com.library.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.entity.Book;
import com.library.entity.CopyStatus;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.entity.Reservation;
import com.library.entity.ReservationStatus;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.ReservationRepository;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            MemberRepository memberRepository,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository) {

        this.reservationRepository = reservationRepository;
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reservation not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Reservation> getActiveReservations() {
        return reservationRepository.findByReservationStatus(
                ReservationStatus.WAITING);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException(
                    "Member not found with id: " + memberId);
        }

        return reservationRepository.findByMemberMemberId(memberId);
    }

    public Reservation createReservation(Long memberId, Long bookId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Member not found with id: " + memberId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Book not found with id: " + bookId));

        if (member.getMemberStatus() != MemberStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Only active members can make reservations.");
        }

        boolean availableCopy = bookCopyRepository
                .findByBookBookId(bookId)
                .stream()
                .anyMatch(copy ->
                        copy.getCopyStatus() == CopyStatus.AVAILABLE);

        if (availableCopy) {
            throw new IllegalArgumentException(
                    "A book copy is available. Please issue the book instead of reserving it.");
        }

        boolean alreadyReserved = reservationRepository
                .existsByMemberMemberIdAndBookBookIdAndReservationStatus(
                        memberId,
                        bookId,
                        ReservationStatus.WAITING);

        if (alreadyReserved) {
            throw new IllegalArgumentException(
                    "This member already has an active reservation for this book.");
        }

        Reservation reservation = new Reservation();

        reservation.setMember(member);
        reservation.setBook(book);
        reservation.setReservationDate(LocalDate.now());
        reservation.setReservationStatus(ReservationStatus.WAITING);

        return reservationRepository.save(reservation);
    }

    public Reservation cancelReservation(Long id) {

        Reservation reservation = getReservationById(id);

        if (reservation.getReservationStatus()
                != ReservationStatus.WAITING) {

            throw new IllegalArgumentException(
                    "Only waiting reservations can be cancelled.");
        }

        reservation.setReservationStatus(
                ReservationStatus.CANCELLED);

        return reservationRepository.save(reservation);
    }
}