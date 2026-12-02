package com.karim.car;

import com.karim.user.User;
import com.karim.user.UserDAO;
import com.karim.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarDAO carDAO;

    @InjectMocks
    private CarService underTest;

    @Test
    void canGetCarByIdWhenCarExists() {
        // given
        Car expectedCar = new Car(UUID.randomUUID(),
                "C0001",
                BigDecimal.valueOf(99.99), Brand.MERCEDES, false);

        when(carDAO.selectCarById(expectedCar.getId())).thenReturn(Optional.of(expectedCar));
        // when
        Car actualCar = underTest.getCarById(expectedCar.getId());
        // then
        assertThat(actualCar).isEqualTo(expectedCar);
        verify(carDAO).selectCarById(expectedCar.getId());
    }

    @Test
    void canThrowExceptionWhenCarDoesNotExist() {
        // given
        UUID nonExistentId = UUID.randomUUID();
        when(carDAO.selectCarById(nonExistentId)).thenReturn(Optional.empty());
        // when & then
        assertThatThrownBy(() -> underTest.getCarById(nonExistentId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Car does not exist");
        verify(carDAO).selectCarById(nonExistentId);
    }

    @Test
    void canReturnAllCarsInDataStore() {
        // given
        List<Car> expectedCarList = List.of(
                new Car(UUID.randomUUID(),
                        "C0001",
                        BigDecimal.valueOf(99.99),
                        Brand.MERCEDES,
                        false),

                new Car(UUID.randomUUID(),
                        "C0002",
                        BigDecimal.valueOf(69.99),
                        Brand.AUDI,
                        true)
        );
        when(carDAO.selectAllCars()).thenReturn(expectedCarList);
        // when
        List<Car> actualCarsList = underTest.getAllCars();
        // then
        assertThat(actualCarsList).isEqualTo(expectedCarList);
        verify(carDAO).selectAllCars();
    }

    @Test
    void canReturnEmptyListWhenNoCarsInDataStore() {
        // given
        when(carDAO.selectAllCars()).thenReturn(List.of());
        // when
        List<Car> actualCarsList = underTest.getAllCars();
        // then
        assertThat(actualCarsList).isEmpty();
        verify(carDAO).selectAllCars();
    }

}