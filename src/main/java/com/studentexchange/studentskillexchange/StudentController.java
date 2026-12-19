
package com.studentexchange.studentskillexchange;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Display the registration page
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        return "register";
    }

    // Process the submitted registration form
    @PostMapping("/register")
    public String registerStudent(
            @ModelAttribute("student") Student student,
            Model model) {

        try {
            studentService.registerStudent(student);

            model.addAttribute(
                    "successMessage",
                    "Registration successful! Your student details have been saved."
            );

            // Clear the form after successful registration
            model.addAttribute("student", new Student());

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());

        } catch (DataIntegrityViolationException e) {
            model.addAttribute(
                    "errorMessage",
                    "This email may already be registered. Please try another email."
            );
        }

        return "register";
    }
}
