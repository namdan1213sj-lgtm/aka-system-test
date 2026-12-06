package aka.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class StringUtilsTest {

    @Test
    @DisplayName("mask() che phần tên email dài hơn 2 ký tự")
    void mask_longLocalPart_keepsFirstTwoChars() {
        assertEquals("ng****@aka.edu.vn", StringUtils.mask("nguyen@aka.edu.vn"));
    }

    @Test
    @DisplayName("mask() che phần tên email có độ dài 1 hoặc 2 ký tự")
    void mask_shortLocalPart_keepsFirstChar() {
        assertEquals("a****@aka.edu.vn", StringUtils.mask("ab@aka.edu.vn"));
        assertEquals("a****@aka.edu.vn", StringUtils.mask("a@aka.edu.vn"));
    }

    @Test
    @DisplayName("mask() giữ nguyên giá trị khi null hoặc không chứa ký tự @")
    void mask_invalidOrNullEmail_returnsOriginal() {
        assertNull(StringUtils.mask(null));
        assertEquals("not-an-email", StringUtils.mask("not-an-email"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "\t\n" })
    @DisplayName("isEmpty() trả về true với chuỗi null, rỗng hoặc chỉ có khoảng trắng")
    void isEmpty_blankInputs_returnsTrue(String input) {
        assertTrue(StringUtils.isEmpty(input));
    }

    @Test
    @DisplayName("isEmpty() trả về false khi chuỗi có nội dung")
    void isEmpty_nonBlankInput_returnsFalse() {
        assertFalse(StringUtils.isEmpty("aka-system"));
    }
}
