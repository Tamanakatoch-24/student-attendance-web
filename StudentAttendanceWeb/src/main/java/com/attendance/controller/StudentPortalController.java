package com.attendance.controller;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.MarksDao;
import com.attendance.dao.StudentDao;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Read-only self-service portal for a logged-in student.
 * Every route here reads the roll number from the session (never from a
 * URL parameter), so a student can only ever see their own records.
 */
@Controller
@RequestMapping("/my")
public class StudentPortalController {

    private final StudentDao studentDao;
    private final AttendanceDao attendanceDao;
    private final MarksDao marksDao;

    public StudentPortalController(StudentDao studentDao, AttendanceDao attendanceDao, MarksDao marksDao) {
        this.studentDao = studentDao;
        this.attendanceDao = attendanceDao;
        this.marksDao = marksDao;
    }

    private String currentRollNo(HttpSession session) {
        return (String) session.getAttribute("studentRollNo");
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        String rollNo = currentRollNo(session);
        model.addAttribute("student", studentDao.findByRollNo(rollNo));
        model.addAttribute("attendancePct", attendanceDao.calculatePercentage(rollNo));
        model.addAttribute("shortage", attendanceDao.hasShortage(rollNo));
        model.addAttribute("threshold", AttendanceDao.SHORTAGE_THRESHOLD);
        model.addAttribute("average", marksDao.getAveragePercentage(rollNo));
        return "my-dashboard";
    }

    @GetMapping("/attendance")
    public String attendance(HttpSession session, Model model) {
        String rollNo = currentRollNo(session);
        model.addAttribute("student", studentDao.findByRollNo(rollNo));
        model.addAttribute("records", attendanceDao.findByStudent(rollNo));
        model.addAttribute("attendancePct", attendanceDao.calculatePercentage(rollNo));
        model.addAttribute("shortage", attendanceDao.hasShortage(rollNo));
        model.addAttribute("threshold", AttendanceDao.SHORTAGE_THRESHOLD);
        return "my-attendance";
    }

    @GetMapping("/marks")
    public String marks(HttpSession session, Model model) {
        String rollNo = currentRollNo(session);
        model.addAttribute("student", studentDao.findByRollNo(rollNo));
        model.addAttribute("records", marksDao.findByStudent(rollNo));
        model.addAttribute("average", marksDao.getAveragePercentage(rollNo));
        return "my-marks";
    }
}
