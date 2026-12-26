package com.utsavpath.repository;

import com.utsavpath.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    java.util.List<Student> findByEmail(String email);
    java.util.List<Student> findByStudentPhone(String studentPhone);
}
