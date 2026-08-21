package com.campus.placement.controller;

import com.campus.placement.entity.Officer;
import com.campus.placement.entity.Student;
import com.campus.placement.repository.OfficerRepository;
import com.campus.placement.repository.StudentRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    private final StudentRepository studentRepository;
    private final OfficerRepository officerRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public HomeController(StudentRepository studentRepository, OfficerRepository officerRepository) {
        this.studentRepository = studentRepository;
        this.officerRepository = officerRepository;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    // ---------- Student login / register ----------

    @GetMapping("/login/student")
    public String studentLoginForm() {
        return "login-student";
    }

    @PostMapping("/login/student")
    public String studentLogin(@RequestParam String email, @RequestParam String password,
                                HttpSession session, Model model) {
        return studentRepository.findByEmail(email)
                .filter(s -> encoder.matches(password, s.getPassword()))
                .map(s -> {
                    session.setAttribute("studentId", s.getId());
                    session.setAttribute("studentName", s.getFullName());
                    return "redirect:/student/dashboard";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Invalid email or password");
                    return "login-student";
                });
    }

    @GetMapping("/register/student")
    public String studentRegisterForm(Model model) {
        model.addAttribute("student", new Student());
        return "register-student";
    }

    @PostMapping("/register/student")
    public String studentRegister(@ModelAttribute Student student, Model model) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            model.addAttribute("error", "Email already registered. Please login.");
            return "register-student";
        }
        if (studentRepository.existsByRegisterNumber(student.getRegisterNumber())) {
            model.addAttribute("error", "Register number already exists.");
            return "register-student";
        }
        student.setPassword(encoder.encode(student.getPassword()));
        studentRepository.save(student);
        return "redirect:/login/student?registered=true";
    }

    // ---------- Officer login ----------

    @GetMapping("/login/officer")
    public String officerLoginForm() {
        return "login-officer";
    }

    @PostMapping("/login/officer")
    public String officerLogin(@RequestParam String email, @RequestParam String password,
                                HttpSession session, Model model) {
        return officerRepository.findByEmail(email)
                .filter(o -> encoder.matches(password, o.getPassword()))
                .map(o -> {
                    session.setAttribute("officerId", o.getId());
                    session.setAttribute("officerName", o.getFullName());
                    return "redirect:/officer/dashboard";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Invalid email or password");
                    return "login-officer";
                });
    }

    // One-time helper so officer accounts can be created without direct DB access.
    @GetMapping("/register/officer")
    public String officerRegisterForm() {
        return "register-officer";
    }

    @PostMapping("/register/officer")
    public String officerRegister(@ModelAttribute Officer officer, Model model) {
        if (officerRepository.findByEmail(officer.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already registered. Please login.");
            return "register-officer";
        }
        officer.setPassword(encoder.encode(officer.getPassword()));
        officerRepository.save(officer);
        return "redirect:/login/officer?registered=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
