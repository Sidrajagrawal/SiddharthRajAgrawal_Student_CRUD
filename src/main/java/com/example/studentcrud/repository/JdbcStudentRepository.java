package com.example.studentcrud.repository;

import com.example.studentcrud.exception.DatabaseException;
import com.example.studentcrud.model.Student;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
public class JdbcStudentRepository implements StudentRepository {

    private static final String TABLE_NAME = "student";
    private static final List<String> ALLOWED_SORT_COLUMNS = List.of("id", "name", "email", "course");

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Student> studentRowMapper = (rs, rowNum) -> Student.builder()
            .id(rs.getInt("id"))
            .name(rs.getString("name"))
            .email(rs.getString("email"))
            .course(rs.getString("course"))
            .build();

    @Override
    public Student save(Student student) {
        String sql = "INSERT INTO " + TABLE_NAME + " (name, email, course) VALUES (?, ?, ?)";
        try {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement preparedStatement = connection.prepareStatement(sql, new String[]{"id"});
                preparedStatement.setString(1, student.getName());
                preparedStatement.setString(2, student.getEmail());
                preparedStatement.setString(3, student.getCourse());
                return preparedStatement;
            }, keyHolder);

            Number generatedKey = keyHolder.getKey();
            if (generatedKey == null) {
                throw new DatabaseException("Failed to generate student identifier.");
            }

            return Student.builder()
                    .id(generatedKey.intValue())
                    .name(student.getName())
                    .email(student.getEmail())
                    .course(student.getCourse())
                    .build();
        } catch (DuplicateKeyException exception) {
            log.error("Duplicate email detected while inserting student: {}", exception.getMessage(), exception);
            throw new DatabaseException("Student email already exists.", HttpStatus.CONFLICT, exception);
        } catch (DataAccessException exception) {
            log.error("Failed to insert student: {}", exception.getMessage(), exception);
            throw new DatabaseException("Failed to create student.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    @Override
    public int update(Student student) {
        String sql = "UPDATE " + TABLE_NAME + " SET name = ?, email = ?, course = ? WHERE id = ?";
        try {
            return jdbcTemplate.update(sql, student.getName(), student.getEmail(), student.getCourse(), student.getId());
        } catch (DuplicateKeyException exception) {
            log.error("Duplicate email detected while updating student id={}: {}", student.getId(), exception.getMessage(), exception);
            throw new DatabaseException("Student email already exists.", HttpStatus.CONFLICT, exception);
        } catch (DataAccessException exception) {
            log.error("Failed to update student id={}: {}", student.getId(), exception.getMessage(), exception);
            throw new DatabaseException("Failed to update student.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    @Override
    public int deleteById(Integer id) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
        try {
            return jdbcTemplate.update(sql, id);
        } catch (DataAccessException exception) {
            log.error("Failed to delete student id={}: {}", id, exception.getMessage(), exception);
            throw new DatabaseException("Failed to delete student.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        String sql = "SELECT id, name, email, course FROM " + TABLE_NAME + " WHERE id = ?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, studentRowMapper, id));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        } catch (DataAccessException exception) {
            log.error("Failed to fetch student id={}: {}", id, exception.getMessage(), exception);
            throw new DatabaseException("Failed to fetch student.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    @Override
    public List<Student> findAll(int page, int size, String sortBy, String sortDirection) {
        String safeSortBy = sanitizeSortBy(sortBy);
        String safeSortDirection = sanitizeSortDirection(sortDirection);
        int offset = page * size;
        String sql = "SELECT id, name, email, course FROM " + TABLE_NAME +
                " ORDER BY " + safeSortBy + " " + safeSortDirection + ", id ASC LIMIT ? OFFSET ?";
        try {
            return jdbcTemplate.query(sql, studentRowMapper, size, offset);
        } catch (DataAccessException exception) {
            log.error("Failed to list students: {}", exception.getMessage(), exception);
            throw new DatabaseException("Failed to retrieve students.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM " + TABLE_NAME;
        try {
            Long count = jdbcTemplate.queryForObject(sql, Long.class);
            return count == null ? 0L : count;
        } catch (DataAccessException exception) {
            log.error("Failed to count students: {}", exception.getMessage(), exception);
            throw new DatabaseException("Failed to count students.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    @Override
    public boolean existsById(Integer id) {
        return exists("SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE id = ?", id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists("SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE email = ?", email);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Integer id) {
        return exists("SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE email = ? AND id <> ?", email, id);
    }

    private boolean exists(String sql, Object... args) {
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, args);
            return count != null && count > 0;
        } catch (DataAccessException exception) {
            log.error("Failed existence check: {}", exception.getMessage(), exception);
            throw new DatabaseException("Failed to validate student data.", HttpStatus.INTERNAL_SERVER_ERROR, exception);
        }
    }

    private String sanitizeSortBy(String sortBy) {
        String candidate = sortBy == null ? "id" : sortBy.trim().toLowerCase(Locale.ROOT);
        return ALLOWED_SORT_COLUMNS.contains(candidate) ? candidate : "id";
    }

    private String sanitizeSortDirection(String sortDirection) {
        String candidate = sortDirection == null ? "asc" : sortDirection.trim().toUpperCase(Locale.ROOT);
        return "DESC".equals(candidate) ? "DESC" : "ASC";
    }
}