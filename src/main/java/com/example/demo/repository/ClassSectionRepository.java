package com.example.demo.repository;

import com.example.demo.entity.ClassSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassSectionRepository extends JpaRepository<ClassSection, Long> {

    boolean existsByNameAndAcademicYear(String name, String academicYear);

    List<ClassSection> findByAcademicYearOrderByNameAsc(String academicYear);

    List<ClassSection> findAllByOrderByAcademicYearDescNameAsc();
}
