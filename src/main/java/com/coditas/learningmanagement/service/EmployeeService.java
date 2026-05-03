package com.coditas.learningmanagement.service;

import com.coditas.learningmanagement.entity.Employee;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {


    public List<EmployeeAnalyticsDto> getEmployeeAnalytics() {

        return enrollmentRepo.findAll().stream()
                .map(e -> {
                    double progress = calculateProgress(e.getEmployee(), e.getCourse());
                    return new EmployeeAnalyticsDto(
                            e.getEmployee().getId(),
                            e.getCourse().getTitle(),
                            progress,
                            e.getStatus()
                    );
                }).toList();
    }


    public List<Employee> filterEmployees(boolean enrolled, boolean benched) {

        if (enrolled && benched) return employeeRepo.findAll();

        if (enrolled)
            return employeeRepo.findEmployeesWithEnrollment();

        if (benched)
            return employeeRepo.findEmployeesWithoutEnrollment();

        return List.of();
    }
}




/*
boolean existsByEmployeeIdAndCourseId(Long empId, Long courseId);

Optional<LectureProgress> findByEmployeeAndLecture(Employee emp, Lecture lecture);

long countByCourse(Course course);

@Query("""
SELECT COUNT(lp)
FROM LectureProgress lp
WHERE lp.employee.id = :empId
AND lp.lecture.course.id = :courseId
AND lp.status = 'COMPLETED'
""")
long countCompleted(Long empId, Long courseId);*/
