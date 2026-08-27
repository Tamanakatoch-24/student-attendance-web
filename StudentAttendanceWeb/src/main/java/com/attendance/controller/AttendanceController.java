package com.attendance.controller;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.StudentDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceDao attendanceDao;
    private final StudentDao studentDao;

    public AttendanceController(AttendanceDao attendanceDao, StudentDao studentDao) {
        this.attendanceDao = attendanceDao;
        this.studentDao = studentDao;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("students", studentDao.findAll());
        return "attendance-form";
    }

    @PostMapping
    public String mark(@RequestParam String rollNo,
                        @RequestParam String date,
                        @RequestParam String status,
                        RedirectAttributes ra) {
        try {
            LocalDate d = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
            attendanceDao.mark(rollNo, d, status);
            ra.addFlashAttribute("message", "Attendance recorded for " + rollNo + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/attendance/" + rollNo;
    }

    @GetMapping("/{rollNo}")
    public String view(@PathVariable String rollNo, Model model) {
        model.addAttribute("student", studentDao.findByRollNo(rollNo));
        model.addAttribute("rollNo", rollNo);
        model.addAttribute("records", attendanceDao.findByStudent(rollNo));
        model.addAttribute("percentage", attendanceDao.calculatePercentage(rollNo));
        model.addAttribute("shortage", attendanceDao.hasShortage(rollNo));
        model.addAttribute("threshold", AttendanceDao.SHORTAGE_THRESHOLD);
        return "attendance-view";
    }
}
