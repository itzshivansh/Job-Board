package com.example.jobboard.controller;

import com.example.jobboard.model.Application;
import com.example.jobboard.model.Job;
import com.example.jobboard.model.User;
import com.example.jobboard.repository.UserRepository;
import com.example.jobboard.service.ApplicationService;
import com.example.jobboard.service.JobService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.example.jobboard.model.NotificationRequest;

@Controller
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;
    private final JobService jobService;

    @Value("${app.upload.dir}")
    private String uploadDir;
    private RestTemplate restTemplate;

    // ✅ Proper constructor injection for all dependencies
    public ApplicationController(ApplicationService applicationService,
                                 JobService jobService,
                                 UserRepository userRepository, RestTemplate restTemplate) {
        this.applicationService = applicationService;
        this.jobService = jobService;
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/apply/{jobId}")
    public String applyForm(@PathVariable Long jobId, Model model) {
        Job job = jobService.get(jobId).orElse(null);
        model.addAttribute("job", job);
        model.addAttribute("application", new Application());
        return "apply-form";
    }

    @PostMapping("/apply/{jobId}")
    public String submit(@PathVariable Long jobId,
                         @ModelAttribute Application application,
                         @RequestParam("resumeFile") MultipartFile resumeFile) throws IOException {
        Job job = jobService.get(jobId).orElse(null);
        application.setJob(job);

        if (resumeFile != null && !resumeFile.isEmpty()) {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String ext = StringUtils.getFilenameExtension(resumeFile.getOriginalFilename());
            String filename = "resume-" + UUID.randomUUID() + (ext != null ? "." + ext : "");
            Path target = uploadPath.resolve(filename);
            Files.copy(resumeFile.getInputStream(), target);

            application.setResumePath("/uploads/" + filename);
        }

        // ✅ Attach logged-in user to application
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String name = auth.getName();
            User u = userRepository.findByEmail(name)
                    .orElseGet(() -> userRepository.findByUsername(name).orElse(null));
            if (u != null) {
                application.setUser(u); // works only if Application has "user" field
            }
        }

        applicationService.save(application);

// send notification to notification-service
try {
    String notifyUrl = "http://localhost:8082/notify";
    NotificationRequest nr = new NotificationRequest();
    nr.setRecipient(application.getUser() != null ? application.getUser().getEmail() : "noreply@example.com");
    nr.setSubject("New application for " + (job != null ? job.getJobTitle() : "a job"));
    nr.setBody("Applicant: " + (application.getUser() != null ? application.getUser().getUsername() : "Unknown") + ", Message: applied for job id " + jobId);
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<NotificationRequest> entity = new HttpEntity<>(nr, headers);
    ResponseEntity<String> resp = restTemplate.postForEntity(notifyUrl, entity, String.class);
} catch (Exception e) {
    System.out.println("Notification service call failed: " + e.getMessage());
}
        return "redirect:/";
    }

    @GetMapping("/admin/applications")
    public String adminApplications(Model model) {
        model.addAttribute("applications", applicationService.all());
        return "admin-applications";
    }

    @PostMapping("/admin/application/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status) {
        applicationService.updateStatus(id, status);
        return "redirect:/admin/applications";
    }
    @GetMapping("/applications")
public String myApplications(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated()) {
        return "redirect:/login";
    }

    String name = auth.getName();
    User u = userRepository.findByEmail(name)
            .orElseGet(() -> userRepository.findByUsername(name).orElse(null));

    if (u != null) {
        model.addAttribute("applications", applicationService.findByUser(u));
    } else {
        model.addAttribute("applications", java.util.Collections.emptyList());
    }

    return "applications"; // → applications.html
}

}
