
package com.studentexchange.studentskillexchange;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Controller
public class ExchangeController {

    private final StudentRepository studentRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;

    public ExchangeController(
            StudentRepository studentRepository,
            ExchangeRequestRepository exchangeRequestRepository) {

        this.studentRepository = studentRepository;
        this.exchangeRequestRepository = exchangeRequestRepository;
    }

    // Display skills offered by other students
    @GetMapping("/skills")
    public String showSkills(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        List<Student> students = studentRepository.findAll()
                .stream()
                .filter(student ->
                        !student.getEmail().equalsIgnoreCase(email))
                .filter(student ->
                        student.getSkills() != null
                                && !student.getSkills().isBlank())
                .toList();

        model.addAttribute("students", students);

        model.addAttribute(
                "sentRequests",
                exchangeRequestRepository.findByRequesterEmail(email)
        );

        model.addAttribute(
                "receivedRequests",
                exchangeRequestRepository.findByReceiverEmail(email)
        );

        return "skills";
    }

    // Send a skill exchange request
    @PostMapping("/skills/request")
    public String sendRequest(
            @RequestParam String receiverEmail,
            @RequestParam String skillName,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        String requesterEmail = authentication.getName();

        final String normalizedReceiverEmail =
                receiverEmail.trim().toLowerCase(Locale.ROOT);

        final String selectedSkillName = skillName.trim();

        if (requesterEmail.equalsIgnoreCase(normalizedReceiverEmail)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You cannot send a request to yourself."
            );
            return "redirect:/skills";
        }

        Student receiver = studentRepository
                .findByEmail(normalizedReceiverEmail)
                .orElse(null);

        if (receiver == null
                || receiver.getSkills() == null
                || selectedSkillName.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Student or skill not found."
            );
            return "redirect:/skills";
        }

        boolean skillAvailable = Arrays.stream(
                        receiver.getSkills().split(","))
                .map(String::trim)
                .anyMatch(skill ->
                        skill.equalsIgnoreCase(selectedSkillName));

        if (!skillAvailable) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "The selected skill is not offered by this student."
            );
            return "redirect:/skills";
        }

        boolean alreadyRequested = exchangeRequestRepository
                .findByRequesterEmail(requesterEmail)
                .stream()
                .anyMatch(request ->
                        request.getReceiverEmail()
                                .equalsIgnoreCase(normalizedReceiverEmail)
                                && request.getSkillName()
                                .equalsIgnoreCase(selectedSkillName)
                                && request.getStatus().equals("PENDING"));

        if (alreadyRequested) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You have already requested this skill."
            );
            return "redirect:/skills";
        }

        ExchangeRequest request = new ExchangeRequest();

        request.setRequesterEmail(requesterEmail);
        request.setReceiverEmail(normalizedReceiverEmail);
        request.setSkillName(selectedSkillName);
        request.setStatus("PENDING");

        exchangeRequestRepository.save(request);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your skill exchange request was sent successfully!"
        );

        return "redirect:/skills";
    }

    // Accept or decline a received request
    @PostMapping("/skills/requests/{id}/status")
    public String updateRequestStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        ExchangeRequest request = exchangeRequestRepository
                .findById(id)
                .orElse(null);

        if (request == null
                || !request.getReceiverEmail()
                .equalsIgnoreCase(authentication.getName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Exchange request not found or not authorized."
            );

            return "redirect:/skills";
        }

        String newStatus = status.toUpperCase(Locale.ROOT);

        if (!newStatus.equals("ACCEPTED")
                && !newStatus.equals("DECLINED")) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Invalid request status."
            );

            return "redirect:/skills";
        }

        if (!request.getStatus().equals("PENDING")) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This request has already been processed."
            );

            return "redirect:/skills";
        }

        request.setStatus(newStatus);
        exchangeRequestRepository.save(request);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Exchange request updated successfully!"
        );

        return "redirect:/skills";
    }
}
