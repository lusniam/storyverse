package com.storyverse.repository;

import com.storyverse.model.Report;
import com.storyverse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {
    
    List<Report> findByStatus(Report.ReportStatus status);
    
    List<Report> findByReporter(User reporter);
    
    List<Report> findByReportedUser(User reportedUser);
}
