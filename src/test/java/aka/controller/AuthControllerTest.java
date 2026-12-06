package aka.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import jakarta.servlet.http.Cookie;

@Tag("smoke")
class AuthControllerTest {

	private final AuthController authController = new AuthController();

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("home() chuyển hướng về /auth/login khi chưa đăng nhập")
	void home_unauthenticated_redirectsToLogin() {
		assertEquals("redirect:/auth/login", authController.home());
	}

	@Test
	@DisplayName("home() chuyển hướng về /admin/dashboard với ROLE_ADMIN")
	void home_adminRole_redirectsToAdminDashboard() {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("admin", "pass",
				List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

		assertEquals("redirect:/admin/dashboard", authController.home());
	}

	@Test
	@DisplayName("home() chuyển hướng về /teacher/dashboard với ROLE_TEACHER")
	void home_teacherRole_redirectsToTeacherDashboard() {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("teacher01",
				"pass", List.of(new SimpleGrantedAuthority("ROLE_TEACHER"))));

		assertEquals("redirect:/teacher/dashboard", authController.home());
	}

	@Test
	@DisplayName("login() nạp rememberedUsername từ cookie vào model khi chưa đăng nhập")
	void login_withRememberedUsernameCookie_addsModelAttribute() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setCookies(new Cookie("remembered_username", "teacher01"));
		Model model = new ConcurrentModel();

		String view = authController.login(request, model);

		assertEquals("auth/login", view);
		assertEquals("teacher01", model.getAttribute("rememberedUsername"));
	}

	@Test
	@DisplayName("login() không nạp rememberedUsername khi cookie trống")
	void login_withBlankCookie_doesNotAddModelAttribute() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setCookies(new Cookie("remembered_username", "   "));
		Model model = new ConcurrentModel();

		String view = authController.login(request, model);

		assertEquals("auth/login", view);
		assertNull(model.getAttribute("rememberedUsername"));
	}

	@Test
	@DisplayName("denied() trả về view auth/access-denied")
	void denied_returnsAccessDeniedView() {
		assertEquals("auth/access-denied", authController.denied());
	}
}
