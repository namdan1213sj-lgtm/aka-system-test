package aka.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import aka.model.Attendance;
import aka.model.School;
import aka.model.SchoolClass;
import aka.model.Teacher;
import aka.repository.AttendanceRepository;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    @DisplayName("existsByTeacherIdAndSchoolIdAndSchoolClassIdAndSessionAndDate() kiểm tra trùng ca điểm danh")
    void existsByCompositeKey_delegatesToRepository() {
        LocalDate date = LocalDate.of(2026, 11, 30);
        when(attendanceRepository.existsByTeacherIdAndSchoolIdAndSchoolClassIdAndSessionAndDate(1, 2, 3, "Sáng", date))
                .thenReturn(true);

        boolean exists = attendanceService.existsByTeacherIdAndSchoolIdAndSchoolClassIdAndSessionAndDate(
                1, 2, 3, "Sáng", date);

        assertTrue(exists);
    }

    @Test
    @DisplayName("findTop5ByTeacherIdOrderByIdDesc() và countByTeacherIdAndStatus() trả về đúng dữ liệu")
    void findTop5AndCountByStatus_returnExpectedResults() {
        Attendance record = Attendance.builder().id(10L).status("APPROVED").build();
        when(attendanceRepository.findTop5ByTeacherIdOrderByIdDesc(5)).thenReturn(List.of(record));
        when(attendanceRepository.countByTeacherIdAndStatus(5, "APPROVED")).thenReturn(4L);

        List<Attendance> top5 = attendanceService.findTop5ByTeacherIdOrderByIdDesc(5);
        long count = attendanceService.countByTeacherIdAndStatus(5, "APPROVED");

        assertEquals(1, top5.size());
        assertEquals(4L, count);
    }

    @Test
    @DisplayName("findById() và save() hoạt động đúng với repository")
    void findByIdAndSave_delegateToRepository() {
        Attendance record = Attendance.builder().id(1L).session("Chiều").build();
        when(attendanceRepository.findById(1L)).thenReturn(Optional.of(record));
        when(attendanceRepository.save(record)).thenReturn(record);

        assertTrue(attendanceService.findById(1L).isPresent());
        assertEquals("Chiều", attendanceService.save(record).getSession());
        verify(attendanceRepository).save(record);
    }

    @Test
    @DisplayName("Attendance helper getters trả về đúng tên giáo viên và trường - lớp")
    void attendanceHelperGetters_returnFormattedNames() {
        Attendance full = Attendance.builder()
                .teacher(Teacher.builder().name("Nguyễn Văn A").build())
                .school(School.builder().name("THPT Lê Lợi").build())
                .schoolClass(SchoolClass.builder().name("10A1").build())
                .build();
        Attendance empty = new Attendance();

        assertEquals("Nguyễn Văn A", full.getTeacherName());
        assertEquals("THPT Lê Lợi - 10A1", full.getSchoolAndClassName());
        assertEquals("Giáo viên", empty.getTeacherName());
        assertEquals("", empty.getSchoolAndClassName());
    }
}
