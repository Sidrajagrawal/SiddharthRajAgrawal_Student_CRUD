package com.example.studentcrud.service;

import com.example.studentcrud.dto.StudentPageResponse;
import com.example.studentcrud.dto.StudentRequest;
import com.example.studentcrud.dto.StudentResponse;
import com.example.studentcrud.exception.DatabaseException;
import com.example.studentcrud.exception.ResourceNotFoundException;
import com.example.studentcrud.model.Student;
import com.example.studentcrud.repository.StudentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        String email = normalize(request.getEmail());
        if (studentRepository.existsByEmail(email)) {
            throw new DatabaseException("Student email already exists.", HttpStatus.CONFLICT);
        }

        Student student = Student.builder()
                .name(normalize(request.getName()))
                .email(email)
                .course(normalize(request.getCourse()))
                .build();

        Student savedStudent = studentRepository.save(student);
        log.info("Student created with id={}", savedStudent.getId());
        return StudentResponse.from(savedStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentPageResponse getStudents(int page, int size, String sortBy, String sortDirection) {
        List<StudentResponse> students = studentRepository.findAll(page, size, sortBy, sortDirection)
                .stream()
                .map(StudentResponse::from)
                .toList();

        long totalElements = studentRepository.countAll();
        int totalPages = size <= 0 ? 0 : (int) Math.ceil((double) totalElements / size);

        return StudentPageResponse.builder()
                .students(students)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Integer id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return StudentResponse.from(student);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Integer id, StudentRequest request) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        String email = normalize(request.getEmail());
        if (studentRepository.existsByEmailAndIdNot(email, id)) {
            throw new DatabaseException("Student email already exists.", HttpStatus.CONFLICT);
        }

        Student updatedStudent = Student.builder()
                .id(existingStudent.getId())
                .name(normalize(request.getName()))
                .email(email)
                .course(normalize(request.getCourse()))
                .build();

        int rowsUpdated = studentRepository.update(updatedStudent);
        if (rowsUpdated == 0) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }

        log.info("Student updated with id={}", id);
        return StudentResponse.from(updatedStudent);
    }

    @Override
    @Transactional
    public void deleteStudent(Integer id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }

        int rowsDeleted = studentRepository.deleteById(id);
        if (rowsDeleted == 0) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }

        log.info("Student deleted with id={}", id);
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}