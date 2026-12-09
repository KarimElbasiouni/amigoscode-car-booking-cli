package com.karim.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private UserService underTest;

    @Test
    void canGetUserByIdWhenUserExists() {
        // given
        User expectedUser = new User(UUID.randomUUID(), "John");
        when(userDAO.selectUserById(expectedUser.getId())).thenReturn(Optional.of(expectedUser));
        // when
        User actualUser = underTest.getUserById(expectedUser.getId());
        // then
        assertThat(actualUser).isEqualTo(expectedUser);
        verify(userDAO).selectUserById(expectedUser.getId());
    }
    @Test
    void canThrowExceptionWhenUserDoesNotExist() {
        // given
        UUID nonExistentId = UUID.randomUUID();
        when(userDAO.selectUserById(nonExistentId)).thenReturn(Optional.empty());
        // when & then
        assertThatThrownBy(() -> underTest.getUserById(nonExistentId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User does not exist");
        verify(userDAO).selectUserById(nonExistentId);
    }

    @Test
    void canReturnAllUsersInDataStore() {
        // given
        List<User> expectedUsersList = List.of(
                new User(UUID.randomUUID(), "John"),
                new User(UUID.randomUUID(), "Mike")
        );
        when(userDAO.selectAllUsers()).thenReturn(expectedUsersList);
        // when
        List<User> actualUsersList = underTest.getAllUsers();
        // then
        assertThat(actualUsersList).isEqualTo(expectedUsersList);
        verify(userDAO).selectAllUsers();
    }

    @Test
    void canReturnEmptyListWhenNoUsersInDataStore() {
        // given
        when(userDAO.selectAllUsers()).thenReturn(List.of());
        // when
        List<User> actualUsersList = underTest.getAllUsers();
        // then
        assertThat(actualUsersList).isEmpty();
        verify(userDAO).selectAllUsers();
    }
}