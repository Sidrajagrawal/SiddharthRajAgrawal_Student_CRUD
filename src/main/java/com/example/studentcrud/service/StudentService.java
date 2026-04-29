package com.example.studentcrud.service;

import com.example.studentcrud.dto.StudentPageResponse;
import com.example.studentcrud.dto.StudentRequest;
import com.example.studentcrud.dto.StudentResponse;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    StudentPageResponse getStudents(int page, int size, String sortBy, String sortDirection);

    StudentResponse getStudentById(Integer id);

    StudentResponse updateStudent(Integer id, StudentRequest request);

    void deleteStudent(Integer id);
}