package com.example.jobboard.service;
import com.example.jobboard.model.User;

import com.example.jobboard.model.Application;
import com.example.jobboard.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public Application save(Application app) {
        return applicationRepository.save(app);
    }

    public List<Application> all() {
        return applicationRepository.findAll();
    }

    public Optional<Application> get(Long id) {
        return applicationRepository.findById(id);
    }

    public Application updateStatus(Long id, String status) {
        return applicationRepository.findById(id)
                .map(a -> { a.setStatus(status); return applicationRepository.save(a); })
                .orElse(null);
    }

    public void delete(Long id) { applicationRepository.deleteById(id); }
    public List<Application> findByUser(User user) {
    return applicationRepository.findByUser(user);
}

}
