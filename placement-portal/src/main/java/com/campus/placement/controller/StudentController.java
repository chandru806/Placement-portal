package com.campus.placement.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.campus.placement.config.FileStorageUtil;
import com.campus.placement.entity.Job;
import com.campus.placement.entity.JobApplication;
import com.campus.placement.entity.Message;
import com.campus.placement.entity.ProjectEntry;
import com.campus.placement.entity.Student;
import com.campus.placement.repository.AnnouncementRepository;
import com.campus.placement.repository.JobApplicationRepository;
import com.campus.placement.repository.JobRepository;
import com.campus.placement.repository.MessageRepository;
import com.campus.placement.repository.ProjectEntryRepository;
import com.campus.placement.repository.StudentRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final MessageRepository messageRepository;
    private final AnnouncementRepository announcementRepository;
    private final ProjectEntryRepository projectEntryRepository;
    private final FileStorageUtil fileStorageUtil;

    public StudentController(StudentRepository studentRepository, JobRepository jobRepository,
                              JobApplicationRepository applicationRepository, MessageRepository messageRepository,
                              AnnouncementRepository announcementRepository, ProjectEntryRepository projectEntryRepository,
                              FileStorageUtil fileStorageUtil) {
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.messageRepository = messageRepository;
        this.announcementRepository = announcementRepository;
        this.projectEntryRepository = projectEntryRepository;
        this.fileStorageUtil = fileStorageUtil;
    }

    private Student currentStudent(HttpSession session) {
        Long id = (Long) session.getAttribute("studentId");
        return studentRepository.findById(id).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Student student = currentStudent(session);
        model.addAttribute("student", student);
        model.addAttribute("jobCount", jobRepository.count());
        model.addAttribute("myApplicationCount", applicationRepository.findByStudentOrderByAppliedDateDesc(student).size());
        model.addAttribute("announcements", announcementRepository.findAllByOrderByPostedDateDesc()
                .stream().limit(5).collect(Collectors.toList()));
        return "student/dashboard";
    }

    // ---------- Profile ----------

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        model.addAttribute("student", currentStudent(session));
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(HttpSession session,
                                 @RequestParam String fullName, @RequestParam String mobileNumber,
                                 @RequestParam String department, @RequestParam String year,
                                 @RequestParam(required = false) Double cgpa,
                                 @RequestParam(required = false) String skills,
                                 @RequestParam(required = false) String aboutYourself,
                                 @RequestParam(required = false) String rollNumber,
                                 @RequestParam(required = false) MultipartFile imageFile,
                                 @RequestParam(required = false) MultipartFile resumeFile) {
        Student student = currentStudent(session);
        student.setFullName(fullName);
        student.setMobileNumber(mobileNumber);
        student.setDepartment(department);
        student.setYear(year);
        student.setCgpa(cgpa);
        student.setSkills(skills);
        student.setAboutYourself(aboutYourself);
        student.setRollNumber(rollNumber);

        String imagePath = fileStorageUtil.store(imageFile, "profile-images");
        if (imagePath != null) student.setImageUrl(imagePath);

        String resumePath = fileStorageUtil.store(resumeFile, "resumes");
        if (resumePath != null) student.setResumeUrl(resumePath);

        studentRepository.save(student);
        session.setAttribute("studentName", student.getFullName());
        return "redirect:/student/profile?saved=true";
    }

    // ---------- Jobs ----------

    @GetMapping("/jobs")
    public String jobs(@RequestParam(required = false) String company, HttpSession session, Model model) {
        Student student = currentStudent(session);
        List<Job> jobs = jobRepository.findAllByOrderByPostedDateDesc();

        if (company != null && !company.isBlank()) {
            jobs = jobs.stream()
                    .filter(j -> j.getCompanyName() != null && j.getCompanyName().equalsIgnoreCase(company))
                    .collect(Collectors.toList());
        }

        model.addAttribute("jobs", jobs);
        model.addAttribute("student", student);
        model.addAttribute("selectedCompany", company);
        model.addAttribute("appliedJobIds", applicationRepository.findByStudentOrderByAppliedDateDesc(student)
                .stream().map(a -> a.getJob().getId()).collect(Collectors.toSet()));
        return "student/jobs";
    }

    @PostMapping("/jobs/{id}/apply")
    public String apply(@PathVariable Long id, HttpSession session, Model model) {
        Student student = currentStudent(session);
        Job job = jobRepository.findById(id).orElseThrow();

        if (applicationRepository.findByStudentAndJob(student, job).isPresent()) {
            return "redirect:/student/jobs?already=true";
        }
        if (!isEligible(student, job)) {
            return "redirect:/student/jobs?notEligible=true";
        }

        JobApplication application = new JobApplication();
        application.setStudent(student);
        application.setJob(job);
        applicationRepository.save(application);
        return "redirect:/student/jobs?applied=true";
    }

    private boolean isEligible(Student student, Job job) {
        boolean deptOk = job.getEligibleDepartments() == null || job.getEligibleDepartments().isBlank()
                || job.getEligibleDepartments().equalsIgnoreCase("ALL")
                || Arrays.stream(job.getEligibleDepartments().split(","))
                    .map(this::normalize).anyMatch(d -> d.equals(normalize(student.getDepartment())));

        boolean yearOk = job.getEligibleYears() == null || job.getEligibleYears().isBlank()
                || job.getEligibleYears().equalsIgnoreCase("ALL")
                || Arrays.stream(job.getEligibleYears().split(","))
                    .map(this::normalize).anyMatch(y -> y.equals(normalize(student.getYear())));

        boolean cgpaOk = job.getMinCgpa() == null || student.getCgpa() == null || student.getCgpa() >= job.getMinCgpa();

        return deptOk && yearOk && cgpaOk;
    }

    // Removes all whitespace and uppercases, so "AI & DS", "AI&DS" and "ai&ds"
    // are all treated as the same value when checking eligibility.
    private String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "").toUpperCase();
    }

    @GetMapping("/applications")
    public String myApplications(HttpSession session, Model model) {
        Student student = currentStudent(session);
        model.addAttribute("applications", applicationRepository.findByStudentOrderByAppliedDateDesc(student));
        return "student/applications";
    }

   @GetMapping("/companies")
public String companies(Model model) {
    List<Job> jobs = jobRepository.findAllByOrderByPostedDateDesc();
    Set<String> companies = jobs.stream().map(Job::getCompanyName).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    java.util.Map<String, Long> companyJobCounts = jobs.stream()
            .collect(Collectors.groupingBy(Job::getCompanyName, java.util.LinkedHashMap::new, Collectors.counting()));
    model.addAttribute("companies", companies);
    model.addAttribute("jobs", jobs);
    model.addAttribute("companyJobCounts", companyJobCounts);
    return "student/companies";
}

    // ---------- Message to placement officer ----------

    @GetMapping("/message")
    public String messageForm(HttpSession session, Model model) {
        model.addAttribute("student", currentStudent(session));
        return "student/message";
    }

    @PostMapping("/message")
    public String sendMessage(@RequestParam String name, @RequestParam String department,
                               @RequestParam String registerNumber, @RequestParam String year,
                               @RequestParam String description) {
        Message message = new Message();
        message.setName(name);
        message.setDepartment(department);
        message.setRegisterNumber(registerNumber);
        message.setYear(year);
        message.setDescription(description);
        messageRepository.save(message);
        return "redirect:/student/message?sent=true";
    }

    // ---------- Announcements ----------

    @GetMapping("/announcements")
    public String announcements(Model model) {
        model.addAttribute("announcements", announcementRepository.findAllByOrderByPostedDateDesc());
        return "student/announcements";
    }

    // ---------- Projects ----------

    @GetMapping("/projects")
    public String projects(HttpSession session, Model model) {
        Student student = currentStudent(session);
        model.addAttribute("projects", projectEntryRepository.findByStudent(student));
        return "student/projects";
    }

    @PostMapping("/projects")
    public String addProject(HttpSession session, @RequestParam String name, @RequestParam String about) {
        Student student = currentStudent(session);
        ProjectEntry entry = new ProjectEntry();
        entry.setStudent(student);
        entry.setName(name);
        entry.setAbout(about);
        projectEntryRepository.save(entry);
        return "redirect:/student/projects";
    }
}
