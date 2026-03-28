package com.swp391.projectmonitoring.controller;

import com.swp391.projectmonitoring.dto.CourseRequest;
import com.swp391.projectmonitoring.dto.CourseResponse;
import com.swp391.projectmonitoring.entity.Course;
import com.swp391.projectmonitoring.service.CourseService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public List<CourseResponse> getAllCourses() {
        return courseService.getAllCourses()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/{courseId}")
    public CourseResponse getCourseById(@PathVariable Long courseId) {
        return toResponse(courseService.getCourseById(courseId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(@RequestBody CourseRequest request) {
        Course course = Course.builder()
                .trimesterId(request.getTrimesterId())
                .subjectId(request.getSubjectId())
                .code(request.getCode())
                .name(request.getName())
                .status(request.getStatus())
                .build();
        return toResponse(courseService.createCourse(course));
    }

    @PutMapping("/{courseId}")
    public CourseResponse updateCourse(@PathVariable Long courseId, @RequestBody CourseRequest request) {
        Course course = Course.builder()
                .trimesterId(request.getTrimesterId())
                .subjectId(request.getSubjectId())
                .code(request.getCode())
                .name(request.getName())
                .status(request.getStatus())
                .build();
        return toResponse(courseService.updateCourse(courseId, course));
    }

    @DeleteMapping("/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long courseId) {
        courseService.deleteCourse(courseId);
    }

    private CourseResponse toResponse(Course course) {
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .trimesterId(course.getTrimesterId())
                .subjectId(course.getSubjectId())
                .code(course.getCode())
                .name(course.getName())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .build();
    }
}
