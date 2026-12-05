package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.AlreadyEnrolledException;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

class CourseEnrollment {
    private final Course course;
    private final Set<String> enrolledStudents;
    private final Queue<String> waitlist;

    public CourseEnrollment(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }

        this.course = course;
        this.enrolledStudents = new HashSet<>();
        this.waitlist = new ArrayDeque<>();
    }

    public boolean enroll(String facultyNumber) {
        if (enrolledStudents.contains(facultyNumber) || waitlist.contains(facultyNumber)) {
            throw new AlreadyEnrolledException("Student is already enrolled");
        }

        if (enrolledStudents.size() < course.capacity()) {
            enrolledStudents.add(facultyNumber);
            return true;
        }

        waitlist.offer(facultyNumber);
        return false;
    }

    public boolean drop(String facultyNumber) {
        if (waitlist.remove(facultyNumber)) {
            return true;
        }

        if (enrolledStudents.contains(facultyNumber)) {
            enrolledStudents.remove(facultyNumber);
            if (!waitlist.isEmpty()) {
                String nextStudent = waitlist.poll();
                enroll(nextStudent);
            }
            return true;
        }

        return false;
    }

    public Course course() {
        return course;
    }

    public int seatedCount() {
        return enrolledStudents.size();
    }

    public int waitlistCount() {
        return waitlist.size();
    }

    public Set<String> seatedIds() {
        return Set.copyOf(enrolledStudents);
    }

    public List<String> waitlistIds() {
        return List.copyOf(waitlist);
    }
}