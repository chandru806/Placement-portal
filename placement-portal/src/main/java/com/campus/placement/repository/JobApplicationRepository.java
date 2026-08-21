package com.campus.placement.repository;

import com.campus.placement.entity.Job;
import com.campus.placement.entity.JobApplication;
import com.campus.placement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStudentOrderByAppliedDateDesc(Student student);
    List<JobApplication> findByJobOrderByAppliedDateDesc(Job job);
    Optional<JobApplication> findByStudentAndJob(Student student, Job job);
    long countByJob(Job job);
}
