package com.attendance.controller;

import com.attendance.dao.StudentDao;
import com.attendance.exception.InvalidDataException;
import com.attendance.model.Student;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentDao studentDao;

    public StudentController(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        List<Student> students = (keyword == null || keyword.isBlank())
                ? studentDao.findAll()
                : studentDao.search(keyword);
        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword);
        return "students";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("isEdit", false);
        return "student-form";
    }

    @PostMapping
    public String create(@ModelAttribute Student student, RedirectAttributes ra) {
        try {
            studentDao.save(student);
            ra.addFlashAttribute("message", "Student added successfully.");
        } catch (InvalidDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/students";
    }

    @GetMapping("/{rollNo}/edit")
    public String editForm(@PathVariable String rollNo, Model model) {
        Student student = studentDao.findByRollNo(rollNo);
        if (student == null) {
            return "redirect:/students";
        }
        model.addAttribute("student", student);
        model.addAttribute("isEdit", true);
        return "student-form";
    }

    @PostMapping("/{rollNo}/update")
    public String update(@PathVariable String rollNo, @ModelAttribute Student student,
                          RedirectAttributes ra) {
        student.setRollNo(rollNo);
        try {
            studentDao.update(student);
            ra.addFlashAttribute("message", "Student updated successfully.");
        } catch (InvalidDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/students";
    }

    @PostMapping("/{rollNo}/delete")
    public String delete(@PathVariable String rollNo, RedirectAttributes ra) {
        try {
            studentDao.delete(rollNo);
            ra.addFlashAttribute("message", "Student deleted.");
        } catch (InvalidDataException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/students";
    }
}
