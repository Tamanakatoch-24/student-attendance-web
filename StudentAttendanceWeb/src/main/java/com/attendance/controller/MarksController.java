package com.attendance.controller;

import com.attendance.dao.MarksDao;
import com.attendance.dao.StudentDao;
import com.attendance.model.MarksRecord;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/marks")
public class MarksController {

    private final MarksDao marksDao;
    private final StudentDao studentDao;

    public MarksController(MarksDao marksDao, StudentDao studentDao) {
        this.marksDao = marksDao;
        this.studentDao = studentDao;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("students", studentDao.findAll());
        return "marks-form";
    }

    @PostMapping
    public String add(@RequestParam String rollNo,
                       @RequestParam String subject,
                       @RequestParam String mstNo,
                       @RequestParam double marksObtained,
                       @RequestParam double maxMarks,
                       RedirectAttributes ra) {
        try {
            MarksRecord record = new MarksRecord(0, rollNo, subject, mstNo, marksObtained, maxMarks);
            marksDao.save(record);
            ra.addFlashAttribute("message", "Marks recorded for " + rollNo + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/marks/" + rollNo;
    }

    @GetMapping("/{rollNo}")
    public String view(@PathVariable String rollNo, Model model) {
        model.addAttribute("student", studentDao.findByRollNo(rollNo));
        model.addAttribute("rollNo", rollNo);
        model.addAttribute("records", marksDao.findByStudent(rollNo));
        model.addAttribute("average", marksDao.getAveragePercentage(rollNo));
        return "marks-view";
    }
}
