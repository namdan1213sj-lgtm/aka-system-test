package aka.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.http.Cookie;

class CookieUtilsTest {

    @Test
    @DisplayName("getCookieValue() trả về null khi request không có cookie")
    void getCookieValue_noCookies_returnsNull() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertNull(CookieUtils.getCookieValue(request, "remembered_username"));
    }

    @Test
    @DisplayName("getCookieValue() trả về đúng giá trị của cookie khớp tên")
    void getCookieValue_matchingCookie_returnsValue() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(
                new Cookie("other", "abc"),
                new Cookie("remembered_username", "teacher01"));

        assertEquals("teacher01", CookieUtils.getCookieValue(request, "remembered_username"));
        assertNull(CookieUtils.getCookieValue(request, "missing"));
    }

    @Test
    @DisplayName("setCookie() tạo cookie với path '/', HttpOnly và maxAge đúng yêu cầu")
    void setCookie_addsConfiguredCookieToResponse() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        CookieUtils.setCookie(response, "remembered_username", "teacher01", 3600);

        Cookie cookie = response.getCookie("remembered_username");
        assertNotNull(cookie);
        assertEquals("teacher01", cookie.getValue());
        assertEquals("/", cookie.getPath());
        assertTrue(cookie.isHttpOnly());
        assertEquals(3600, cookie.getMaxAge());
    }

    @Test
    @DisplayName("deleteCookie() đặt maxAge = 0 và giá trị null để xóa cookie")
    void deleteCookie_setsMaxAgeZeroAndNullValue() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        CookieUtils.deleteCookie(response, "remembered_username");

        Cookie cookie = response.getCookie("remembered_username");
        assertNotNull(cookie);
        assertNull(cookie.getValue());
        assertEquals("/", cookie.getPath());
        assertTrue(cookie.isHttpOnly());
        assertEquals(0, cookie.getMaxAge());
    }
}
