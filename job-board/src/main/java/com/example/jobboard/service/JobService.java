package com.example.jobboard.service;

import com.example.jobboard.model.Job;
import com.example.jobboard.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> list(String title, String location) {
        boolean hasTitle = title != null && !title.isBlank();
        boolean hasLocation = location != null && !location.isBlank();
        if (hasTitle || hasLocation) {
            return jobRepository.findByJobTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(
                    hasTitle ? title : "", hasLocation ? location : ""
            );
        }
        return jobRepository.findAll();
    }

    public Job save(Job job) {
        return jobRepository.save(job);
    }

    public Optional<Job> get(Long id) {
        return jobRepository.findById(id);
    }

    public void delete(Long id) {
        jobRepository.deleteById(id);
    }
}
