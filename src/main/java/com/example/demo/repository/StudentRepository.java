package com.example.demo.repository;

import com.example.demo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByRollNumber(String rollNumber);

    long countByClassSectionId(Long classSectionId);

    List<Student> findByClassSectionIdOrderByLastNameAscFirstNameAsc(Long classSectionId);

    /**
     * Case-insensitive search across first name, last name, and roll number.
     * A {@code null} term matches all; a {@code null} active flag ignores the status filter.
     * Fetch-joins the class section so the response can show placement without an N+1.
     */
    @Query("""
            SELECT s FROM Student s
            LEFT JOIN FETCH s.classSection
            WHERE (:active IS NULL OR s.active = :active)
              AND (:search IS NULL
                   OR LOWER(s.firstName)  LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(s.lastName)   LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY s.lastName, s.firstName
            """)
    List<Student> search(@Param("search") String search, @Param("active") Boolean active);
}
