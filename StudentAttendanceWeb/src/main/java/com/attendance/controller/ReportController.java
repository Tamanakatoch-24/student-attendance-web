package com.attendance.controller;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.MarksDao;
import com.attendance.dao.StudentDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/report")
public class ReportController {

    private final StudentDao studentDao;
    private final AttendanceDao attendanceDao;
    private final MarksDao marksDao;

    public ReportController(StudentDao studentDao, AttendanceDao attendanceDao, MarksDao marksDao) {
        this.studentDao = studentDao;
        this.attendanceDao = attendanceDao;
        this.marksDao = marksDao;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("students", studentDao.findAll());
        return "report-form";
    }

    @GetMapping("/{rollNo}")
    public String view(@PathVariable String rollNo, Model model) {
        model.addAttribute("student", studentDao.findByRollNo(rollNo));
        model.addAttribute("rollNo", rollNo);
        model.addAttribute("attendancePct", attendanceDao.calculatePercentage(rollNo));
        model.addAttribute("shortage", attendanceDao.hasShortage(rollNo));
        model.addAttribute("threshold", AttendanceDao.SHORTAGE_THRESHOLD);
        model.addAttribute("marks", marksDao.findByStudent(rollNo));
        model.addAttribute("average", marksDao.getAveragePercentage(rollNo));
        return "report";
    }
}
