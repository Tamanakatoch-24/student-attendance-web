package com.attendance.controller;

import com.attendance.dao.FacultyDao;
import com.attendance.dao.StudentDao;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final FacultyDao facultyDao;
    private final StudentDao studentDao;

    public AuthController(FacultyDao facultyDao, StudentDao studentDao) {
        this.facultyDao = facultyDao;
        this.studentDao = studentDao;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doFacultyLogin(@RequestParam String username,
                                  @RequestParam String password,
                                  HttpSession session,
                                  Model model) {
        if (facultyDao.login(username, password)) {
            session.setAttribute("username", username);
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid username or password.");
        model.addAttribute("activeTab", "faculty");
        return "login";
    }

    @PostMapping("/student-login")
    public String doStudentLogin(@RequestParam String rollNo,
                                  @RequestParam String password,
                                  HttpSession session,
                                  Model model) {
        if (studentDao.authenticate(rollNo, password)) {
            session.setAttribute("studentRollNo", rollNo);
            return "redirect:/my/dashboard";
        }
        model.addAttribute("error", "Invalid roll number or password.");
        model.addAttribute("activeTab", "student");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
