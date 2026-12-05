package com.karim.car;


import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CarArrayDataAccessServiceTest {


    private final CarArrayDataAccessService underTest = new CarArrayDataAccessService();

    @Test
    void canReturnAllCars() {
        // given
        // when
        List<Car> carsList = underTest.selectAllCars();
        // then
        assertThat(carsList).hasSize(5);
    }

    @Test
    void canReturnCarWhenCarIDIsInDataStore() {
        // given
        UUID carId = UUID.fromString("4d81bb82-586d-48fc-aca6-100d26d948d4");

        // when
        Optional<Car> actualCar = underTest.selectCarById(carId);
        // then
        assertThat(actualCar).hasValueSatisfying(car ->{
            assertThat(car.getId()).isEqualTo(carId);
            assertThat(car.getRegNumber()).isEqualTo("C0001");
            assertThat(car.getRentalPricePerDay()).isEqualTo(BigDecimal.valueOf(90));
            assertThat(car.getBrand()).isEqualTo(Brand.TESLA);
            assertThat(car.isElectric()).isTrue();
        });
    }

    @Test
    void canReturnEmptyOptionalWhenIDIsNotInDataStore() {
        // given
        UUID carId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        // when
        Optional<Car> actualCar = underTest.selectCarById(carId);
        // then
        assertThat(actualCar).isEmpty();
    }
}