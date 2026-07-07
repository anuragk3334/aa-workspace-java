package com.example.demo.repository;

import com.example.demo.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByStudent_ClassSectionIdAndAttendanceDate(Long classSectionId, LocalDate attendanceDate);

    List<AttendanceRecord> findByStudentIdInAndAttendanceDate(Collection<Long> studentIds, LocalDate attendanceDate);

    boolean existsByStudentIdAndAttendanceDate(Long studentId, LocalDate attendanceDate);
}
