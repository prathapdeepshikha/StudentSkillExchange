
package com.studentexchange.studentskillexchange;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Student registerStudent(Student student) {

        if (student.getFullName() == null
                || student.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Full name is required.");
        }

        if (student.getEmail() == null
                || student.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required.");
        }

        if (student.getPassword() == null
                || student.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required.");
        }

        String email = student.getEmail()
                .trim()
                .toLowerCase();

        if (studentRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        student.setFullName(student.getFullName().trim());
        student.setEmail(email);

        // Hash the password before saving it.
        student.setPassword(
                passwordEncoder.encode(student.getPassword()));

        return studentRepository.save(student);
    }
}
