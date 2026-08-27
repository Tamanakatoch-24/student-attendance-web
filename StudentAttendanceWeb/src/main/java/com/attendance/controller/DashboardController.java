package com.attendance.controller;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.MarksDao;
import com.attendance.dao.StudentDao;
import com.attendance.model.Student;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final StudentDao studentDao;
    private final AttendanceDao attendanceDao;
    private final MarksDao marksDao;

    public DashboardController(StudentDao studentDao, AttendanceDao attendanceDao, MarksDao marksDao) {
        this.studentDao = studentDao;
        this.attendanceDao = attendanceDao;
        this.marksDao = marksDao;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        List<Student> students = studentDao.findAll();

        long shortageCount = students.stream()
                .filter(s -> attendanceDao.hasShortage(s.getRollNo()))
                .count();

        model.addAttribute("username", session.getAttribute("username"));
        model.addAttribute("totalStudents", students.size());
        model.addAttribute("overallAttendance", attendanceDao.calculateOverallPercentage());
        model.addAttribute("shortageCount", shortageCount);
        model.addAttribute("marksEntryCount", marksDao.countTotalEntries());
        return "dashboard";
    }
}
