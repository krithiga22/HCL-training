package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentPatchRequest;
import com.example.studentmanagement.dto.StudentRequest;
import com.example.studentmanagement.dto.StudentResponse;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.InvalidRequestException;
import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void shouldReturnAllStudentsMappedToResponses() {
        Student s1 = new Student("Aarav", "aarav@example.com", "CSE", 20);
        ReflectionTestUtils.setField(s1, "id", 1L);
        Student s2 = new Student("Diya", "diya@example.com", "IT", 21);
        ReflectionTestUtils.setField(s2, "id", 2L);

        when(studentRepository.findAll()).thenReturn(List.of(s1, s2));

        List<StudentResponse> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        assertEquals("Aarav", result.get(0).getName());
        assertEquals("IT", result.get(1).getDepartment());
        verify(studentRepository).findAll();
    }

    @Test
    void shouldReturnStudentWhenIdExists() {
        Student student = new Student("Ananya", "ananya@example.com", "CSE", 21);
        ReflectionTestUtils.setField(student, "id", 10L);

        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudentById(10L);

        assertEquals(10L, response.getId());
        assertEquals("Ananya", response.getName());
        assertEquals("ananya@example.com", response.getEmail());
        verify(studentRepository).findById(10L);
    }

    @Test
    void shouldThrowNotFoundWhenStudentDoesNotExist() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(99L));
        verify(studentRepository).findById(99L);
    }

    @Test
    void shouldCreateStudentWithTrimmedFields() {
        StudentRequest request = new StudentRequest();
        request.setName("  Karthik  ");
        request.setEmail("  karthik@example.com ");
        request.setDepartment(" ECE ");
        request.setAge(22);

        Student saved = new Student("Karthik", "karthik@example.com", "ECE", 22);
        ReflectionTestUtils.setField(saved, "id", 5L);

        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        StudentResponse response = studentService.createStudent(request);

        assertEquals(5L, response.getId());
        assertEquals("Karthik", response.getName());
        assertEquals("ECE", response.getDepartment());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void shouldUpdateExistingStudent() {
        Student existing = new Student("Old Name", "old@example.com", "MECH", 20);
        ReflectionTestUtils.setField(existing, "id", 3L);

        StudentRequest request = new StudentRequest();
        request.setName("New Name");
        request.setEmail("new@example.com");
        request.setDepartment("CSE");
        request.setAge(21);

        when(studentRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        StudentResponse updated = studentService.updateStudent(3L, request);

        assertEquals("New Name", updated.getName());
        assertEquals("CSE", updated.getDepartment());
        assertEquals(21, updated.getAge());
        verify(studentRepository).findById(3L);
        verify(studentRepository).save(existing);
    }

    @Test
    void shouldRejectEmptyPatchWithoutCallingRepository() {
        StudentPatchRequest emptyPatch = new StudentPatchRequest();

        assertThrows(InvalidRequestException.class, () -> studentService.patchStudent(1L, emptyPatch));
        verify(studentRepository, never()).findById(any());
        verify(studentRepository, never()).save(any());
    }

    @Test
    void shouldPatchOnlyProvidedFields() {
        Student existing = new Student("Priya", "priya@example.com", "IT", 20);
        ReflectionTestUtils.setField(existing, "id", 7L);

        StudentPatchRequest patch = new StudentPatchRequest();
        patch.setAge(23);

        when(studentRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        StudentResponse patched = studentService.patchStudent(7L, patch);

        assertEquals("Priya", patched.getName());
        assertEquals("IT", patched.getDepartment());
        assertEquals(23, patched.getAge());
        verify(studentRepository).save(existing);
    }

    @Test
    void shouldDeleteExistingStudent() {
        Student existing = new Student("Rahul", "rahul@example.com", "EEE", 21);
        ReflectionTestUtils.setField(existing, "id", 4L);

        when(studentRepository.findById(4L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(4L);

        verify(studentRepository).findById(4L);
        verify(studentRepository).delete(existing);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingMissingStudent() {
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(404L));
        verify(studentRepository, never()).delete(any());
    }
}
