
package com.studentexchange.studentskillexchange;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final StudentRepository studentRepository;

    public DashboardController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        Student student = studentRepository
                .findByEmail(email)
                .orElse(null);

        model.addAttribute("student", student);

        return "dashboard";
    }
}
