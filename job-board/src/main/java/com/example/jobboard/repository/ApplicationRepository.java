package com.example.jobboard.repository;

import com.example.jobboard.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.jobboard.model.User;
import java.util.*;
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
List<Application> findByUser(User user);

}
