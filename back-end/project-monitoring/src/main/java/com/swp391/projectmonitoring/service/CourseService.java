package com.swp391.projectmonitoring.service;

import com.swp391.projectmonitoring.entity.Course;
import com.swp391.projectmonitoring.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    public Course createCourse(Course course) {
        course.setCourseId(null);
        if (course.getCreatedAt() == null) {
            course.setCreatedAt(java.time.LocalDateTime.now());
        }
        return courseRepository.save(course);
    }

    public Course updateCourse(Long courseId, Course course) {
        Course existing = getCourseById(courseId);
        existing.setTrimesterId(course.getTrimesterId());
        existing.setSubjectId(course.getSubjectId());
        existing.setCode(course.getCode());
        existing.setName(course.getName());
        existing.setStatus(course.getStatus());
        return courseRepository.save(existing);
    }

    public void deleteCourse(Long courseId) {
        Course existing = getCourseById(courseId);
        courseRepository.delete(existing);
    }
}
