package aka.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import aka.model.RoleName;
import aka.model.Teacher;
import aka.model.User;
import aka.service.UserService;

@ExtendWith(MockitoExtension.class)
class SecurityUtilsTest {

    @Mock
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("getUser() trả về null khi chưa đăng nhập")
    void getUser_unauthenticated_returnsNull() {
        SecurityContextHolder.clearContext();

        assertNull(SecurityUtils.getUser(userService));
        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("getUser() trả về null khi principal là anonymousUser")
    void getUser_anonymousUser_returnsNull() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("anonymousUser", null, List.of()));

        assertNull(SecurityUtils.getUser(userService));
        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("getUser() và getTeacher() trả về đúng User/Teacher đang đăng nhập")
    void getUserAndTeacher_authenticated_returnsExpectedEntities() {
        Teacher teacher = Teacher.builder().id(10).name("Nguyễn Văn A").build();
        User user = User.builder()
                .id(1)
                .username("teacher01")
                .role(RoleName.ROLE_TEACHER)
                .teacher(teacher)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "teacher01",
                        "pass",
                        List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))));
        when(userService.findByUsername("teacher01")).thenReturn(Optional.of(user));

        assertEquals(user, SecurityUtils.getUser(userService));
        assertEquals(teacher, SecurityUtils.getTeacher(userService));
    }

    @Test
    @DisplayName("populate() gán đầy đủ thông tin user và teacherName vào Model")
    void populate_authenticatedWithTeacher_populatesModel() {
        Teacher teacher = Teacher.builder().id(10).name("Trần Thị B").build();
        User user = User.builder()
                .username("admin01")
                .role(RoleName.ROLE_ADMIN)
                .teacher(teacher)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin01",
                        "pass",
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        when(userService.findByUsername("admin01")).thenReturn(Optional.of(user));

        Model model = new ConcurrentModel();
        SecurityUtils.populate(model, userService);

        assertEquals(user, model.getAttribute("currentUser"));
        assertEquals(teacher, model.getAttribute("teacher"));
        assertEquals("Trần Thị B", model.getAttribute("teacherName"));
        assertEquals("ROLE_ADMIN", model.getAttribute("userRole"));
    }

    @Test
    @DisplayName("populate() dùng teacherName mặc định 'Giáo viên' khi chưa đăng nhập")
    void populate_unauthenticated_usesDefaultTeacherName() {
        Model model = new ConcurrentModel();
        SecurityUtils.populate(model, userService);

        assertNull(model.getAttribute("currentUser"));
        assertNull(model.getAttribute("teacher"));
        assertEquals("Giáo viên", model.getAttribute("teacherName"));
        assertNull(model.getAttribute("userRole"));
    }
}
