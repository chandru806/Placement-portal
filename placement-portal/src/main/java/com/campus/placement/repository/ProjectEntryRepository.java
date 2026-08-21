package com.campus.placement.repository;

import com.campus.placement.entity.ProjectEntry;
import com.campus.placement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectEntryRepository extends JpaRepository<ProjectEntry, Long> {
    List<ProjectEntry> findByStudent(Student student);
}
