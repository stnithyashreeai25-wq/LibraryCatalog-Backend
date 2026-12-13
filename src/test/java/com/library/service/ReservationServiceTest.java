
package com.library.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.library.entity.Book;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.entity.Reservation;
import com.library.entity.ReservationStatus;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.MemberRepository;
import com.library.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookCopyRepository bookCopyRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Member member;
    private Book book;

    @BeforeEach
    void setUp() {
        member = new Member();
        member.setMemberId(1L);
        member.setMemberStatus(MemberStatus.ACTIVE);

        book = new Book();
        book.setBookId(1L);
        book.setTitle("Clean Code");
    }

    @Test
    void createReservationSuccessfully() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));
        when(bookCopyRepository.findByBookBookId(1L))
                .thenReturn(List.of());
        when(reservationRepository
                .existsByMemberMemberIdAndBookBookIdAndReservationStatus(
                        1L, 1L, ReservationStatus.WAITING))
                .thenReturn(false);
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result =
                reservationService.createReservation(1L, 1L);

        assertNotNull(result);
        assertEquals(ReservationStatus.WAITING,
                result.getReservationStatus());
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void inactiveMemberCannotMakeReservation() {
        member.setMemberStatus(MemberStatus.INACTIVE);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(1L, 1L));

        verify(reservationRepository, never())
                .save(any(Reservation.class));
    }

    @Test
    void duplicateActiveReservationIsRejected() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));
        when(bookCopyRepository.findByBookBookId(1L))
                .thenReturn(List.of());
        when(reservationRepository
                .existsByMemberMemberIdAndBookBookIdAndReservationStatus(
                        1L, 1L, ReservationStatus.WAITING))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(1L, 1L));

        verify(reservationRepository, never())
                .save(any(Reservation.class));
    }
}
