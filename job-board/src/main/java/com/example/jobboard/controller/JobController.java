package com.example.jobboard.controller;

import com.example.jobboard.model.Job;
import com.example.jobboard.service.JobService;
import org.springframework.beans.factory.annotation.Value;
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

@Controller
public class JobController {

    private final JobService jobService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String title,
                       @RequestParam(required = false) String location,
                       Model model) {
        model.addAttribute("jobs", jobService.list(title, location));
        model.addAttribute("title", title);
        model.addAttribute("location", location);
        return "index";
    }

    @GetMapping("/job/{id}")
    public String details(@PathVariable Long id, Model model) {
        Job job = jobService.get(id).orElse(null);
        model.addAttribute("job", job);
        return "job-details";
    }

    @GetMapping("/job/new")
    public String newJob(Model model) {
        model.addAttribute("job", new Job());
        return "new-job";
    }

    @PostMapping("/job")
    public String create(@ModelAttribute Job job,
                         @RequestParam("imageFile") MultipartFile imageFile) throws IOException {

        if (imageFile != null && !imageFile.isEmpty()) {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
            String ext = StringUtils.getFilenameExtension(imageFile.getOriginalFilename());
            String filename = "company-" + UUID.randomUUID() + (ext != null ? "." + ext : "");
            Path target = uploadPath.resolve(filename);
            Files.copy(imageFile.getInputStream(), target);
            job.setImageUrl("/uploads/" + filename);
        }
        jobService.save(job);
        return "redirect:/";
    }

    @PostMapping("/job/{id}/delete")
    public String delete(@PathVariable Long id) {
        jobService.delete(id);
        return "redirect:/";
    }
}
