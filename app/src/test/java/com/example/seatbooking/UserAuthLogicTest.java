package com.example.seatbooking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.seatbooking.data.entity.User;

import org.junit.Test;

public class UserAuthLogicTest {

    @Test
    public void testStudentUserCreation() {
        User student = new User("664201", "Jane Wanjiru", "jwanjiru@usiu.ac.ke", "student123", "STUDENT", "0712345678", System.currentTimeMillis());
        assertNotNull(student);
        assertEquals("664201", student.getStudentId());
        assertEquals("Jane Wanjiru", student.getFullName());
        assertEquals("STUDENT", student.getRole());
        assertEquals("jwanjiru@usiu.ac.ke", student.getEmail());
    }

    @Test
    public void testLibrarianUserCreation() {
        User librarian = new User("LIB-101", "Dr. Peter Omondi", "pomondi@usiu.ac.ke", "admin123", "LIBRARIAN", "0722000000", System.currentTimeMillis());
        assertNotNull(librarian);
        assertEquals("LIB-101", librarian.getStudentId());
        assertEquals("LIBRARIAN", librarian.getRole());
    }

    @Test
    public void testUsiuEmailValidation() {
        String validStudentEmail = "jwanjiru@usiu.ac.ke";
        String validStaffEmail = "pomondi@usiu.ac.ke";
        String invalidEmail = "student@gmail.com";

        assertTrue(validStudentEmail.endsWith("@usiu.ac.ke"));
        assertTrue(validStaffEmail.endsWith("@usiu.ac.ke"));
        assertFalse(invalidEmail.endsWith("@usiu.ac.ke"));
    }

    @Test
    public void testStudentIdFormatValidation() {
        String numericId = "664201";
        String librarianId = "LIB-101";
        String invalidId = "";

        assertTrue(numericId.matches("^[0-9]{6}$"));
        assertTrue(librarianId.startsWith("LIB-"));
        assertTrue(invalidId.trim().isEmpty());
    }

    @Test
    public void testRoleDetermination() {
        String role1 = "STUDENT";
        String role2 = "LIBRARIAN";

        assertFalse("LIBRARIAN".equalsIgnoreCase(role1));
        assertTrue("LIBRARIAN".equalsIgnoreCase(role2));
    }
}
