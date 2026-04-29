package com.example.studentcrud.repository;

import com.example.studentcrud.model.Student;
import java.util.List;
import java.util.Optional;

public interface StudentRepository {

    Student save(Student student);

    int update(Student student);

    int deleteById(Integer id);

    Optional<Student> findById(Integer id);

    List<Student> findAll(int page, int size, String sortBy, String sortDirection);

    long countAll();

    boolean existsById(Integer id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Integer id);
}