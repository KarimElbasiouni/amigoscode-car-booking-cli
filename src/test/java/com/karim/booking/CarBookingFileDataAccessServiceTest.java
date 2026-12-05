package com.karim.booking;

import com.karim.car.Brand;
import com.karim.car.Car;
import com.karim.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class CarBookingFileDataAccessServiceTest {
    private CarBookingFileDataAccessService underTest;
    private User user;
    private Car car;
    private CarBooking carBooking;

    @BeforeEach
    void setUp() throws IOException {
        Files.deleteIfExists(Path.of("bookings.dat"));
        Files.deleteIfExists(Path.of("numOfBookings.dat"));
        Files.deleteIfExists(Path.of("tempWriting.dat"));
        user = new User(UUID.randomUUID(), "John");
        car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);
        LocalDateTime bookedAt = LocalDateTime.now();
        carBooking = new CarBooking(
                UUID.randomUUID(),
                user,
                car,
                startDate,
                endDate,
                BigDecimal.valueOf(199.98),
                BookingStatus.ACTIVE,
                bookedAt
        );
        underTest = new CarBookingFileDataAccessService();

    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(Path.of("bookings.dat"));
        Files.deleteIfExists(Path.of("numOfBookings.dat"));
        Files.deleteIfExists(Path.of("tempWriting.dat"));
    }

    @Test
    void canSaveCarBooking() {
        // given
        // when
        underTest.saveCarBooking(carBooking);
        Optional<CarBooking> storedCarBooking = underTest.selectCarBookingById(carBooking.getId());
        // then
        assertThat(storedCarBooking).hasValue(carBooking);
    }

    @Test
    void canDeleteCarBooking() {
        // given
        underTest.saveCarBooking(carBooking);
        // when
        underTest.deleteCarBooking(carBooking);
        Optional<CarBooking> storedCarBooking = underTest.selectCarBookingById(carBooking.getId());
        // then
        assertThat(storedCarBooking).hasValueSatisfying(carBooking ->
                assertThat(carBooking.getStatus()).isEqualTo(BookingStatus.CANCELLED)
        );

    }

    @Test
    void canReturnAllCarBookings() {
        // given
        underTest.saveCarBooking(carBooking);
        // when
        List<CarBooking> allBookingList = underTest.selectAllCarBookings();
        // then
        assertThat(allBookingList).hasSize(1);
        assertThat(allBookingList.getFirst()).isEqualTo(carBooking);
    }

    @Test
    void canReturnCarBookingsMadeByUserWithAGivenUserId() {
        // given
        underTest.saveCarBooking(carBooking);
        // when
        List<CarBooking> userBookingList = underTest.selectCarBookingsByUserId(carBooking.getUser().getId());
        // then
        assertThat(userBookingList).hasSize(1);
        assertThat(userBookingList.getFirst()).isEqualTo(carBooking);
    }
    @Test
    void canReturnEmptyListWhenUserMadeNoBookings() {
        // given
        UUID userId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        // when
        List<CarBooking> userBookingList = underTest.selectCarBookingsByUserId(userId);
        // then
        assertThat(userBookingList).isEmpty();
    }

    @Test
    void canReturnCarBookingWithGivenCarBookingId() {
        // given
        underTest.saveCarBooking(carBooking);
        // when
        Optional<CarBooking> actualCarBooking = underTest.selectCarBookingById(carBooking.getId());
        // then
        assertThat(actualCarBooking).hasValue(carBooking);
    }

    @Test
    void canReturnEmptyOptionalWhenCarBookingIdDoesNotExist() {
        // given
        UUID carBookingId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        // when
        Optional<CarBooking> actualCarBooking = underTest.selectCarBookingById(carBookingId);
        // then
        assertThat(actualCarBooking).isEqualTo(Optional.empty());
    }
}