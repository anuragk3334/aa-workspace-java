package com.example.demo.controller;

import com.example.demo.dto.AssignStudentRequest;
import com.example.demo.dto.ClassSectionRequest;
import com.example.demo.dto.ClassSectionResponse;
import com.example.demo.dto.StudentResponse;
import com.example.demo.service.ClassSectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/class-sections")
@RequiredArgsConstructor
public class ClassSectionController {

    private final ClassSectionService classSectionService;

    @GetMapping
    public List<ClassSectionResponse> list(@RequestParam(required = false) String academicYear) {
        return classSectionService.list(academicYear);
    }

    @GetMapping("/{id}")
    public ClassSectionResponse get(@PathVariable Long id) {
        return classSectionService.getById(id);
    }

    @PostMapping
    public ResponseEntity<ClassSectionResponse> create(
            @Valid @RequestBody ClassSectionRequest request,
            UriComponentsBuilder uriBuilder) {
        var created = classSectionService.create(request);
        URI location = uriBuilder.path("/api/v1/class-sections/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ClassSectionResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ClassSectionRequest request) {
        return classSectionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classSectionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/students")
    public List<StudentResponse> students(@PathVariable Long id) {
        return classSectionService.listStudents(id);
    }

    @PostMapping("/{id}/students")
    public ResponseEntity<Void> assignStudent(
            @PathVariable Long id,
            @Valid @RequestBody AssignStudentRequest request) {
        classSectionService.assignStudent(id, request.studentId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/students/{studentId}")
    public ResponseEntity<Void> removeStudent(
            @PathVariable Long id,
            @PathVariable Long studentId) {
        classSectionService.removeStudent(id, studentId);
        return ResponseEntity.noContent().build();
    }
}
