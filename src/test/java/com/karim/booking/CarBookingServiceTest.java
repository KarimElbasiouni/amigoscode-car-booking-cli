package com.karim.booking;

import com.karim.car.Brand;
import com.karim.car.Car;
import com.karim.car.CarService;
import com.karim.user.User;
import com.karim.user.UserService;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.print.Book;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarBookingServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private CarService carService;

    @Mock
    private CarBookingDAO carBookingDAO;

    @InjectMocks
    private CarBookingService underTest;

    @Test
    void canBookCarWhenFieldsAreValid() {
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carService.getCarById(car.getId())).thenReturn(car);
        when(carBookingDAO.selectAllCarBookings()).thenReturn(Collections.emptyList());



        // when
        CarBooking carBooking = underTest.bookCar(user.getId(), car.getId(), startDate, endDate);
        // then
        verify(carBookingDAO).saveCarBooking(carBooking);
        assertThat(carBooking.getCar()).isEqualTo(car);
        assertThat(carBooking.getUser()).isEqualTo(user);
        assertThat(carBooking.getBookedAt()).isNotNull();
        assertThat(carBooking.getStartDate()).isEqualTo(startDate);
        assertThat(carBooking.getEndDate()).isEqualTo(endDate);
        assertThat(carBooking.getId()).isNotNull();
        assertThat(carBooking.getStatus()).isEqualTo(BookingStatus.ACTIVE);
        assertThat(carBooking.getPrice())
                .isEqualTo(car.getRentalPricePerDay()
                .multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(startDate, endDate))));

    }

    @Test
    void canThrowExceptionWhenUserIsNotFoundInDataStore(){
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);

        when(userService.getUserById(user.getId())).thenThrow(new RuntimeException("User does not exist"));

        // when & then
        assertThatThrownBy(() -> underTest.bookCar(user.getId(), car.getId(), startDate, endDate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User does not exist");
        verify(carBookingDAO, never()).saveCarBooking(any(CarBooking.class));
    }

    @Test
    void canThrowExceptionWhenCarIsNotFoundInDataStore(){
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carService.getCarById(car.getId())).thenThrow(new RuntimeException("Car does not exist"));

        // when & then
        assertThatThrownBy(() -> underTest.bookCar(user.getId(), car.getId(), startDate, endDate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Car does not exist");
        verify(carBookingDAO, never()).saveCarBooking(any(CarBooking.class));
    }

    @Test
    void canThrowExceptionWhenCarIsNotAvailable(){
        // given
        List<CarBooking> carBookingList = new ArrayList<>();
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carService.getCarById(car.getId())).thenReturn(car);
        when(carBookingDAO.selectAllCarBookings()).thenReturn(carBookingList);



        // when
        carBookingList.add(underTest.bookCar(user.getId(), car.getId(), startDate, endDate));
        // then
        assertThat(carBookingList.get(0).getStatus()).isEqualTo(BookingStatus.ACTIVE);
        assertThatThrownBy(() -> underTest.bookCar(user.getId(), car.getId(), startDate, endDate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Car is not available");
        verify(carBookingDAO).saveCarBooking(any(CarBooking.class));
    }

    @Test
    void canThrowExceptionWhenStartAndEndDateAreOnTheSameDay(){
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate;

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carService.getCarById(car.getId())).thenReturn(car);

        // when & then
        assertThatThrownBy(() -> underTest.bookCar(user.getId(), car.getId(), startDate, endDate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid Date Choice: Start and End Date must not be on the same day");
        verify(carBookingDAO, never()).saveCarBooking(any(CarBooking.class));
    }
    @Test
    void canThrowExceptionWhenStartDateIsInThePast(){
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now().minusDays(3);
        LocalDate endDate = startDate.plusDays(6);

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carService.getCarById(car.getId())).thenReturn(car);

        // when & then
        assertThatThrownBy(() -> underTest.bookCar(user.getId(), car.getId(), startDate, endDate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid Date Choice: Start Date must not be in the past");
        verify(carBookingDAO, never()).saveCarBooking(any(CarBooking.class));
    }
    @Test
    void canThrowExceptionWhenEndDateIsBeforeStartDate(){
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.minusDays(3);

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carService.getCarById(car.getId())).thenReturn(car);

        // when & then
        assertThatThrownBy(() -> underTest.bookCar(user.getId(), car.getId(), startDate, endDate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid Date Choice: Start Date must not be after End Date");
        verify(carBookingDAO, never()).saveCarBooking(any(CarBooking.class));
    }

    @Test
    void canDeleteCarBookingWhenBookingIsActive() {
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);
        LocalDateTime bookedAt = LocalDateTime.now();
        CarBooking carBooking = new CarBooking(
                UUID.randomUUID(),
                user,
                car,
                startDate,
                endDate,
                BigDecimal.valueOf(198.98),
                BookingStatus.ACTIVE,
                bookedAt
        );

        when(carBookingDAO.selectCarBookingById(carBooking.getId())).thenReturn(Optional.of(carBooking));

        // when
        underTest.deleteCarBookingById(carBooking.getId());
        // then
        verify(carBookingDAO).deleteCarBooking(carBooking);
    }

    @Test
    void canThrowExceptionWhenBookingIsNotFoundInDataStore() {
        // given

        when(carBookingDAO.selectCarBookingById(any(UUID.class)))
                .thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> underTest.deleteCarBookingById(UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No such car booking exists. Please enter a valid Car Booking Id");
        verify(carBookingDAO, never()).deleteCarBooking(any(CarBooking.class));
    }

    @Test
    void canThrowExceptionWhenBookingIsAlreadyCancelled() {
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);
        LocalDateTime bookedAt = LocalDateTime.now();
        CarBooking carBooking = new CarBooking(
                UUID.randomUUID(),
                user,
                car,
                startDate,
                endDate,
                BigDecimal.valueOf(198.98),
                BookingStatus.CANCELLED,
                bookedAt
        );

        when(carBookingDAO.selectCarBookingById(carBooking.getId())).thenReturn(Optional.of(carBooking));

        // when & then
        assertThatThrownBy(() -> underTest.deleteCarBookingById(carBooking.getId()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Booking Already Deleted: Booking was already cancelled previously");
        verify(carBookingDAO, never()).deleteCarBooking(any(CarBooking.class));
    }

    @Test
    void canReturnUserBookingsWhenUserHasMadeBookings() {
        //given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);
        LocalDateTime bookedAt = LocalDateTime.now();
        CarBooking carBooking = new CarBooking(
                UUID.randomUUID(),
                user,
                car,
                startDate,
                endDate,
                BigDecimal.valueOf(198.98),
                BookingStatus.ACTIVE,
                bookedAt
        );
        List<CarBooking> expectedBookingList = List.of(carBooking);
        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carBookingDAO.selectCarBookingsByUserId(user.getId())).thenReturn(expectedBookingList);

        // when
        List<CarBooking> userCarBookingList = underTest.getUserBookings(user.getId());
        // then
        verify(userService).getUserById(user.getId());
        verify(carBookingDAO).selectCarBookingsByUserId(user.getId());
        assertThat(userCarBookingList).isEqualTo(expectedBookingList);
    }
    @Test
    void canThrowExceptionWhenNoBookingsHaveBeenMadeByAUser() {
        //given
        User user = new User(UUID.randomUUID(), "John");
        List<CarBooking> expectedBookingList = List.of();

        when(userService.getUserById(user.getId())).thenReturn(user);
        when(carBookingDAO.selectCarBookingsByUserId(user.getId())).thenReturn(expectedBookingList);

        // when & then
        assertThatThrownBy(() -> underTest.getUserBookings(user.getId()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No Bookings have been made by " + user.toString());
        verify(userService).getUserById(user.getId());
        verify(carBookingDAO).selectCarBookingsByUserId(user.getId());
    }

    @Test
    void canGetAllBookingsWhenBookingsHaveBeenMade() {
        // given
        User user = new User(UUID.randomUUID(), "John");
        Car car = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(2);
        LocalDateTime bookedAt = LocalDateTime.now();
        CarBooking carBooking = new CarBooking(
                UUID.randomUUID(),
                user,
                car,
                startDate,
                endDate,
                BigDecimal.valueOf(198.98),
                BookingStatus.ACTIVE,
                bookedAt
        );
        List<CarBooking> expectedBookingList = List.of(carBooking);
        when(carBookingDAO.selectAllCarBookings()).thenReturn(expectedBookingList);
        // when
        List<CarBooking> allBookings = underTest.getAllBookings();
        // then
        assertThat(allBookings).isEqualTo(expectedBookingList);
        verify(carBookingDAO).selectAllCarBookings();
    }
    @Test
    void canThrowExceptionWhenThereAreNoBookingsInDataStore() {
        // given
        List<CarBooking> expectedBookingList = List.of();
        when(carBookingDAO.selectAllCarBookings()).thenReturn(expectedBookingList);
        // when & then
        assertThatThrownBy(() -> underTest.getAllBookings())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No Bookings have been made.");
        verify(carBookingDAO).selectAllCarBookings();
    }
}