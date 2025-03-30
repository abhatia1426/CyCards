package com.cs309.tutorial.course;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping(value="/student")
public class StudentController {
	
	@Autowired
	StudentRepository studentRepo;
	
	@Autowired
	CourseRepository courseRepo;
	
	@PostMapping("/create")
	public void createStudent() {
		Student student = new Student();
		studentRepo.save(student);
	}
	
	@GetMapping("/get")
	public Student getStudent(@RequestParam Long id) {
		return studentRepo.getOne(id);
	}

	@PostMapping("/registerCourse")
	public String registerCourse(@RequestParam Long studentId, @RequestParam Long courseId) {
		Optional<Student> studentOpt = studentRepo.findById(studentId);
		Optional<Course> courseOpt = courseRepo.findById(courseId);

		if (studentOpt.isPresent() && courseOpt.isPresent()) {
			Student student = studentOpt.get();
			Course course = courseOpt.get();

			// Manually manage registration
			CourseRegistration registration = new CourseRegistration();
			registration.setStudent(student);
			registration.setCourse(course);
			registration.setRegisteredAt(LocalDateTime.now());

			// Add registration to the student's set of registrations
			student.getRegistrations().add(registration);

			// Save the updated student (since registration is part of the student entity)
			studentRepo.save(student);

			return "Student successfully registered for the course!";
		}
		return "Student or Course not found!";
	}

}
