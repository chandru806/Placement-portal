package com.campus.placement.controller;

import com.campus.placement.entity.*;
import com.campus.placement.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/officer")
public class OfficerController {

    private final OfficerRepository officerRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final MessageRepository messageRepository;
    private final AnnouncementRepository announcementRepository;

    public OfficerController(OfficerRepository officerRepository, StudentRepository studentRepository,
                              JobRepository jobRepository, JobApplicationRepository applicationRepository,
                              MessageRepository messageRepository, AnnouncementRepository announcementRepository) {
        this.officerRepository = officerRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.messageRepository = messageRepository;
        this.announcementRepository = announcementRepository;
    }

    private Officer currentOfficer(HttpSession session) {
        Long id = (Long) session.getAttribute("officerId");
        return officerRepository.findById(id).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        model.addAttribute("officer", currentOfficer(session));
        model.addAttribute("studentCount", studentRepository.count());
        model.addAttribute("jobCount", jobRepository.count());
        model.addAttribute("applicationCount", applicationRepository.count());
        model.addAttribute("unreadMessages", messageRepository.findAllByOrderBySentDateDesc()
                .stream().filter(m -> !m.isReadByOfficer()).count());
        model.addAttribute("recentJobs", jobRepository.findAllByOrderByPostedDateDesc().stream().limit(5).toList());
        model.addAttribute("recentMessages", messageRepository.findAllByOrderBySentDateDesc().stream().limit(5).toList());
        return "officer/dashboard";
    }

    // ---------- Jobs ----------

    @GetMapping("/jobs/new")
    public String newJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "officer/post-job";
    }

    @PostMapping("/jobs")
    public String createJob(HttpSession session, @RequestParam String companyName, @RequestParam String role,
                             @RequestParam(required = false) String jobLink, @RequestParam String description,
                             @RequestParam(required = false) String eligibleDepartments,
                             @RequestParam(required = false) String eligibleYears,
                             @RequestParam(required = false) Double minCgpa,
                             @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate lastDateToApply) {
        Job job = new Job();
        job.setCompanyName(companyName);
        job.setRole(role);
        job.setJobLink(jobLink);
        job.setDescription(description);
        job.setEligibleDepartments(eligibleDepartments);
        job.setEligibleYears(eligibleYears);
        job.setMinCgpa(minCgpa);
        job.setLastDateToApply(lastDateToApply);
        job.setPostedBy(currentOfficer(session));
        jobRepository.save(job);
        return "redirect:/officer/jobs?posted=true";
    }

    @GetMapping("/jobs")
    public String jobs(Model model) {
        model.addAttribute("jobs", jobRepository.findAllByOrderByPostedDateDesc());
        model.addAttribute("applicationRepository", applicationRepository);
        return "officer/jobs";
    }

    @GetMapping("/jobs/{id}/applicants")
    public String applicants(@PathVariable Long id, Model model) {
        Job job = jobRepository.findById(id).orElseThrow();
        List<JobApplication> applications = applicationRepository.findByJobOrderByAppliedDateDesc(job);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        model.addAttribute("statuses", JobApplication.ApplicationStatus.values());
        return "officer/applicants";
    }

    @PostMapping("/applications/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status) {
        JobApplication application = applicationRepository.findById(id).orElseThrow();
        application.setStatus(JobApplication.ApplicationStatus.valueOf(status));
        applicationRepository.save(application);
        return "redirect:/officer/jobs/" + application.getJob().getId() + "/applicants";
    }

    // ---------- Students directory ----------

    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        return "officer/students";
    }

    // ---------- Messages ----------

    @GetMapping("/messages")
    public String messages(Model model) {
        List<Message> messages = messageRepository.findAllByOrderBySentDateDesc();
        messages.forEach(m -> m.setReadByOfficer(true));
        messageRepository.saveAll(messages);
        model.addAttribute("messages", messages);
        return "officer/messages";
    }

    // ---------- Announcements ----------

    @GetMapping("/announcements")
    public String announcements(Model model) {
        model.addAttribute("announcements", announcementRepository.findAllByOrderByPostedDateDesc());
        return "officer/announcements";
    }

    @GetMapping("/announcements/new")
    public String newAnnouncementForm(Model model) {
        model.addAttribute("announcement", new Announcement());
        model.addAttribute("types", Announcement.AnnouncementType.values());
        return "officer/post-announcement";
    }

    @PostMapping("/announcements")
    public String createAnnouncement(HttpSession session, @RequestParam String title,
                                      @RequestParam String content, @RequestParam String type) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setType(Announcement.AnnouncementType.valueOf(type));
        announcement.setPostedBy(currentOfficer(session));
        announcementRepository.save(announcement);
        return "redirect:/officer/announcements?posted=true";
    }
}
