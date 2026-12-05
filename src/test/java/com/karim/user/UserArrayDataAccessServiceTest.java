package com.karim.user;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserArrayDataAccessServiceTest {

    private final UserArrayDataAccessService underTest = new UserArrayDataAccessService();

    @Test
    void canReturnAllUsers() {
        // given
        // when
        List<User> usersList = underTest.selectAllUsers();
        // then
        assertThat(usersList).hasSize(5);
    }

    @Test
    void canReturnUserWhenUserIDIsInDataStore() {
        // given
        UUID userId = UUID.fromString("07ff3906-2fff-416e-87ee-0571d44ebf26");

        // when
        Optional<User> actualUser = underTest.selectUserById(userId);
        // then
        assertThat(actualUser).hasValueSatisfying(user ->{
            assertThat(user.getId()).isEqualTo(userId);
            assertThat(user.getName()).isEqualTo("Nelson");
        });
    }

    @Test
    void canReturnEmptyOptionalWhenIDIsNotInDataStore() {
        // given
        UUID userId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        // when
        Optional<User> actualUser = underTest.selectUserById(userId);
        // then
        assertThat(actualUser).isEmpty();
    }
}