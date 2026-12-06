package aka.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DateUtilsTest {

    @Test
    @DisplayName("today() và formatToday() trả về ngày hiện tại theo định dạng dd/MM/yyyy")
    void today_returnsCurrentDateFormatted() {
        String expected = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        assertEquals(expected, DateUtils.today());
        assertEquals(expected, DateUtils.formatToday());
        assertNotNull(DateUtils.today());
    }

    @Test
    @DisplayName("format() và formatDate() định dạng đúng ngày hợp lệ")
    void format_validDate_returnsFormattedString() {
        LocalDate date = LocalDate.of(2026, 11, 30);

        assertEquals("30/11/2026", DateUtils.format(date));
        assertEquals("30/11/2026", DateUtils.formatDate(date));
    }

    @Test
    @DisplayName("format() trả về chuỗi rỗng khi date là null")
    void format_nullDate_returnsEmptyString() {
        assertEquals("", DateUtils.format(null));
        assertEquals("", DateUtils.formatDate(null));
    }

    @ParameterizedTest
    @CsvSource({
        "2, Thứ 2",
        "3, Thứ 3",
        "4, Thứ 4",
        "5, Thứ 5",
        "6, Thứ 6",
        "7, Thứ 7",
        "8, Chủ nhật",
        "9, Thứ 9"
    })
    @DisplayName("dayText() và getDayOfWeekText() chuyển đổi đúng thứ trong tuần")
    void dayText_validValues_returnsExpectedLabel(Integer day, String expected) {
        assertEquals(expected, DateUtils.dayText(day));
        assertEquals(expected, DateUtils.getDayOfWeekText(day));
    }

    @Test
    @DisplayName("dayText() trả về 'Chưa xác định' khi day là null")
    void dayText_nullDay_returnsUnknown() {
        assertEquals("Chưa xác định", DateUtils.dayText(null));
        assertEquals("Chưa xác định", DateUtils.getDayOfWeekText(null));
    }
}
