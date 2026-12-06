package aka.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import aka.model.User;
import aka.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("updatePassword() mã hóa mật khẩu mới và lưu user")
    void updatePassword_encodesPasswordAndSavesUser() {
        User user = User.builder()
                .id(1)
                .username("teacher01")
                .password("old_hash")
                .build();
        when(passwordEncoder.encode("newSecret123")).thenReturn("encoded_hash");

        userService.updatePassword(user, "newSecret123");

        assertEquals("encoded_hash", user.getPassword());
        verify(passwordEncoder).encode("newSecret123");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("findByUsernameOrEmail() truyền cùng identifier cho cả username và email")
    void findByUsernameOrEmail_delegatesWithIdentifier() {
        User user = User.builder().username("teacher01").build();
        when(userRepository.findFirstByUsernameOrTeacherEmail("teacher01@aka.edu.vn", "teacher01@aka.edu.vn"))
                .thenReturn(Optional.of(user));

        Optional<User> result = userService.findByUsernameOrEmail("teacher01@aka.edu.vn");

        assertTrue(result.isPresent());
        assertEquals("teacher01", result.get().getUsername());
    }

    @Test
    @DisplayName("existsByUsername() trả về đúng trạng thái từ repository")
    void existsByUsername_returnsRepositoryResult() {
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        when(userRepository.existsByUsername("unknown")).thenReturn(false);

        assertTrue(userService.existsByUsername("admin"));
        assertFalse(userService.existsByUsername("unknown"));
    }

    @Test
    @DisplayName("save() và deleteById() gọi đúng phương thức của repository")
    void saveAndDelete_delegateToRepository() {
        User user = User.builder().username("newuser").build();
        when(userRepository.save(user)).thenReturn(user);

        User saved = userService.save(user);
        userService.deleteById(99);

        assertEquals("newuser", saved.getUsername());
        verify(userRepository).save(user);
        verify(userRepository).deleteById(99);
    }
}
