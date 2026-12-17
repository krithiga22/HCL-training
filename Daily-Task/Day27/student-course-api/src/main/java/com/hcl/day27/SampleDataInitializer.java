package com.hcl.day27;

import com.hcl.day27.entity.Course;
import com.hcl.day27.entity.Department;
import com.hcl.day27.entity.Student;
import com.hcl.day27.repository.CourseRepository;
import com.hcl.day27.repository.DepartmentRepository;
import com.hcl.day27.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SampleDataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public SampleDataInitializer(
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository,
            StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (departmentRepository.count() > 0 || courseRepository.count() > 0 || studentRepository.count() > 0) {
            return;
        }

        Department cse = departmentRepository.save(new Department("CSE", "Computer Science"));
        Department it = departmentRepository.save(new Department("IT", "Information Technology"));

        Course springCourse = courseRepository.save(new Course("CS301", "Spring Boot", 4));
        Course sqlCourse = courseRepository.save(new Course("CS302", "MySQL Mastery", 3));

        Student s1 = new Student("Aarav", "aarav@hcl.edu", cse);
        s1.enrollCourse(springCourse);
        s1.enrollCourse(sqlCourse);

        Student s2 = new Student("Bhavya", "bhavya@hcl.edu", it);
        s2.enrollCourse(springCourse);

        Student s3 = new Student("Charan", "charan@hcl.edu", cse);
        s3.enrollCourse(sqlCourse);

        studentRepository.save(s1);
        studentRepository.save(s2);
        studentRepository.save(s3);
    }
}
