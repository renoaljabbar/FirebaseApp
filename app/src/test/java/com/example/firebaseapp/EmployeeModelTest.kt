package com.example.firebaseapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.valiktor.ConstraintViolationException
import org.valiktor.i18n.mapToMessage
import java.util.Locale

class EmployeeModelTest {

    @Test
    fun testValidEmployeeCreation() {
        val employee = EmployeeModel(
            empID = "emp-001",
            empName = "Depandi Enda",
            empEmail = "depandi@example.com",
            empAge = 25,
            empSalary = 7500000L
        )
        assertNotNull(employee)
        assertEquals("Depandi Enda", employee.empName)
        assertEquals("depandi@example.com", employee.empEmail)
        assertEquals(25, employee.empAge)
        assertEquals(7500000L, employee.empSalary)
    }

    @Test
    fun testEmptyConstructorForFirebase() {
        // Firebase Realtime Database requires a default no-arg constructor
        val emptyEmployee = EmployeeModel()
        assertNotNull(emptyEmployee)
    }

    @Test
    fun testNameTooShortThrowsConstraintViolation() {
        try {
            EmployeeModel(
                empID = "emp-002",
                empName = "Al", // kurang dari 3 karakter
                empEmail = "al@example.com",
                empAge = 25,
                empSalary = 5000000L
            )
            fail("Harus melempar ConstraintViolationException karena nama terlalu pendek")
        } catch (ex: ConstraintViolationException) {
            val violations = ex.constraintViolations.toList()
            assertTrue(violations.any { it.property == "empName" })
        }
    }

    @Test
    fun testInvalidEmailThrowsConstraintViolation() {
        try {
            EmployeeModel(
                empID = "emp-003",
                empName = "Budi Santoso",
                empEmail = "budiexample.com", // email tanpa @
                empAge = 30,
                empSalary = 6000000L
            )
            fail("Harus melempar ConstraintViolationException karena email tidak valid")
        } catch (ex: ConstraintViolationException) {
            val violations = ex.constraintViolations.toList()
            assertTrue(violations.any { it.property == "empEmail" })
        }
    }

    @Test
    fun testAgeOutOfRangeThrowsConstraintViolation() {
        try {
            EmployeeModel(
                empID = "emp-004",
                empName = "Rina Marlina",
                empEmail = "rina@example.com",
                empAge = 15, // kurang dari 17
                empSalary = 5000000L
            )
            fail("Harus melempar ConstraintViolationException karena umur < 17")
        } catch (ex: ConstraintViolationException) {
            val violations = ex.constraintViolations.toList()
            assertTrue(violations.any { it.property == "empAge" })
        }
    }

    @Test
    fun testSalaryDigitsOutOfRangeThrowsConstraintViolation() {
        try {
            EmployeeModel(
                empID = "emp-005",
                empName = "Doni Setiawan",
                empEmail = "doni@example.com",
                empAge = 28,
                empSalary = 50000L // 5 digit, harus 6-10 digit
            )
            fail("Harus melempar ConstraintViolationException karena pendapatan < 6 digit")
        } catch (ex: ConstraintViolationException) {
            val violations = ex.constraintViolations.toList()
            assertTrue(violations.any { it.property == "empSalary" })
        }
    }

    @Test
    fun testValiktorIndonesianMapping() {
        try {
            EmployeeModel(
                empID = "emp-006",
                empName = "Bo",
                empEmail = "bukan_email",
                empAge = 10,
                empSalary = 100L
            )
            fail("Harus melempar ConstraintViolationException")
        } catch (ex: ConstraintViolationException) {
            val message = ex.constraintViolations
                .mapToMessage(baseName = "messages", locale = Locale("id", "ID"))
                .joinToString("\n") { "${it.property}: ${it.message}" }
            println("Hasil pemetaan pesan Bahasa Indonesia:\n$message")
            assertNotNull(message)
        }
    }
}
