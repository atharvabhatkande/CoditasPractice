package com.coditas.learningmanagement.service;

import com.coditas.learningmanagement.entity.Course;
import com.coditas.learningmanagement.entity.Employee;
import com.coditas.learningmanagement.entity.Enrollment;
import com.coditas.learningmanagement.entity.Lecture;
import com.coditas.learningmanagement.enums.EnrollmentStatus;
import com.coditas.learningmanagement.enums.LearningProgressStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class LectureProgress {

    public void markLectureComplete(Long lectureId, Employee emp) {

        Lecture lecture = lectureRepo.findById(lectureId)
                .orElseThrow(() -> new RuntimeException("Lecture not found"));

        // check enrollment
        if (!enrollmentRepo.existsByEmployeeAndCourse(emp, lecture.getCourse())) {
            throw new RuntimeException("Not enrolled in course");
        }

        LectureProgress progress = progressRepo
                .findByEmployeeAndLecture(emp, lecture)
                .orElse(new LectureProgress());

        progress.setEmployee(emp);
        progress.setLecture(lecture);
        progress.setStatus(LearningProgressStatus.COMPLETED);

        progressRepo.save(progress);

        updateEnrollmentProgress(emp, lecture.getCourse());
    }

    public double calculateProgress(Employee emp, Course course) {

        long total = lectureRepo.countByCourse(course);
        long completed = progressRepo.countCompleted(emp.getId(), course.getId());

        return (completed * 100.0) / total;
    }


    private void updateEnrollmentProgress(Employee emp, Course course) {

        double progress = calculateProgress(emp, course);

        Enrollment enrollment = enrollmentRepo
                .findByEmployeeAndCourse(emp, course)
                .orElseThrow();

        if (progress == 100.0) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setEndDate(LocalDate.now());

            generateCertificate(emp, course);
        } else {
            enrollment.setStatus(EnrollmentStatus.IN_PROGRESS);
        }

        enrollmentRepo.save(enrollment);
    }

}
