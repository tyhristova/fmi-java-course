package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsDashboardImpl implements StatisticsDashboard {
    private final Map<String, CourseEnrollment> courses;
    private final Map<String, Student> students;

    public StatisticsDashboardImpl(Map<String, CourseEnrollment> courses, Map<String, Student> students) {
        this.courses = courses;
        this.students = students;
    }

    @Override
    public Set<Course> getMostContestedCourses() {
        List<CourseEnrollment> enrollments = new ArrayList<>(courses.values());

        enrollments.sort(getContentionComparator());

        Set<Course> result = new LinkedHashSet<>();

        for (CourseEnrollment enrollment : enrollments) {
            result.add(enrollment.course());
        }

        return Collections.unmodifiableSet(result);
    }

    @Override
    public List<Student> getBusiestStudents() {
        List<Student> result = new ArrayList<>(students.values());

        result.sort(getStudentLoadComparator());

        return List.copyOf(result);
    }

    @Override
    public Map<String, Integer> countStudentsPerCourse() {
        Map<String, Integer> result = new HashMap<>();

        for (Map.Entry<String, CourseEnrollment> entry : courses.entrySet()) {
            result.put(entry.getKey(), entry.getValue().seatedCount());
        }

        return Collections.unmodifiableMap(result);
    }

    @Override
    public Set<Student> getEnrolledStudents(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }

        CourseEnrollment enrollment = courses.get(courseCode);

        if (enrollment == null) {
            throw new CourseNotEnlistedException("Course is not enlisted");
        }

        Set<Student> result = new HashSet<>();

        for (String facultyNumber : enrollment.seatedIds()) {
            result.add(students.get(facultyNumber));
        }

        return Collections.unmodifiableSet(result);
    }

    @Override
    public List<Student> getWaitlist(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }

        CourseEnrollment enrollment = courses.get(courseCode);

        if (enrollment == null) {
            throw new CourseNotEnlistedException("Course is not enlisted");
        }

        List<Student> result = new ArrayList<>();

        for (String facultyNumber : enrollment.waitlistIds()) {
            result.add(students.get(facultyNumber));
        }

        return List.copyOf(result);
    }

    private int countEnrolledCourses(String facultyNumber) {
        int count = 0;

        for (CourseEnrollment enrollment : courses.values()) {
            if (enrollment.seatedIds().contains(facultyNumber)) {
                count++;
            }
        }

        return count;
    }

    private Comparator<CourseEnrollment> getContentionComparator() {
        return new Comparator<>() {
            @Override
            public int compare(CourseEnrollment a, CourseEnrollment b) {
                int result = Integer.compare(b.waitlistCount(), a.waitlistCount());

                if (result != 0) {
                    return result;
                }

                result = Integer.compare(b.seatedCount(), a.seatedCount());

                if (result != 0) {
                    return result;
                }

                return a.course().title().compareTo(b.course().title());
            }
        };
    }

    private Comparator<Student> getStudentLoadComparator() {
        return new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                int loadComparison = Integer.compare(
                    countEnrolledCourses(b.facultyNumber()),
                    countEnrolledCourses(a.facultyNumber())
                );

                if (loadComparison != 0) {
                    return loadComparison;
                }

                return a.facultyNumber().compareTo(b.facultyNumber());
            }
        };
    }
}
