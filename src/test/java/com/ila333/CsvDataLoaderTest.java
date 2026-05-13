package com.ila333;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестирование загрузки данных из CSV")
class CsvDataLoaderTest {

    private CsvDataLoader loader;

    @BeforeEach
    void setUp() {
        loader = new CsvDataLoader();
    }

    @Test
    @DisplayName("Тест 1: Проверка загрузки файла и размера списка")
    @Order(1)
    void testLoadEmployeesFileExists() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        assertNotNull(employees, "Список сотрудников не должен быть null");
        assertEquals(5, employees.size(), "Должно быть загружено 5 сотрудников");

        System.out.println("✓ Тест 1 пройден: загружено " + employees.size() + " сотрудников");
    }

    @Test
    @DisplayName("Тест 2: Проверка корректности данных первого сотрудника")
    @Order(2)
    void testFirstEmployeeData() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        Employee first = employees.get(0);

        assertEquals(1, first.getId(), "ID должен быть 1");
        assertEquals("Иван Петров", first.getName(), "Имя должно быть 'Иван Петров'");
        assertEquals("Male", first.getGender(), "Пол должен быть 'Male'");
        assertEquals(75000.50, first.getSalary(), 0.01, "Зарплата должна быть 75000.50");
        assertEquals("1990-05-15", first.getBirthDate().toString(), "Дата рождения должна быть 1990-05-15");

        System.out.println("✓ Тест 2 пройден: данные первого сотрудника корректны");
    }

    @Test
    @DisplayName("Тест 3: Проверка генерации ID подразделений")
    @Order(3)
    void testDepartmentIdGeneration() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        // Получаем подразделения
        Department itDept = employees.get(0).getDepartment();
        Department hrDept = employees.get(1).getDepartment();
        Department financeDept = employees.get(3).getDepartment();

        // Проверяем, что ID генерируются автоматически
        assertTrue(itDept.getId() > 0, "ID подразделения должен быть больше 0");
        assertTrue(hrDept.getId() > 0, "ID подразделения должен быть больше 0");
        assertTrue(financeDept.getId() > 0, "ID подразделения должен быть больше 0");

        // Проверяем, что у разных подразделений разные ID
        assertNotEquals(itDept.getId(), hrDept.getId(), "ID разных подразделений должны отличаться");
        assertNotEquals(itDept.getId(), financeDept.getId(), "ID разных подразделений должны отличаться");

        System.out.println("✓ Тест 3 пройден: ID подразделений генерируются корректно");
    }

    @Test
    @DisplayName("Тест 4: Проверка, что одинаковые подразделения не дублируются")
    @Order(4)
    void testDepartmentsNotDuplicated() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        // У нас 3 сотрудника в IT - все должны ссылаться на один объект Department
        Department firstItDept = employees.get(0).getDepartment();
        Department secondItDept = employees.get(2).getDepartment();
        Department thirdItDept = employees.get(4).getDepartment();

        // Проверяем, что это один и тот же объект
        assertSame(firstItDept, secondItDept, "Оба IT-сотрудника должны ссылаться на одно подразделение");
        assertSame(firstItDept, thirdItDept, "Оба IT-сотрудника должны ссылаться на одно подразделение");

        System.out.println("✓ Тест 4 пройден: подразделения не дублируются");
    }

    @Test
    @DisplayName("Тест 5: Проверка типа возвращаемого списка")
    @Order(5)
    void testReturnTypeIsListOfEmployee() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        // Проверяем, что это список
        assertTrue(employees instanceof List, "Результат должен быть списком");

        // Проверяем, что все элементы - Employee
        for (Employee emp : employees) {
            assertTrue(emp instanceof Employee, "Каждый элемент должен быть Employee");
        }

        System.out.println("✓ Тест 5 пройден: возвращен корректный List<Employee>");
    }

    @Test
    @DisplayName("Тест 6: Проверка обработки несуществующего файла")
    @Order(6)
    void testFileNotFound() {
        Exception exception = assertThrows(Exception.class, () -> {
            loader.loadEmployees("not_exist.csv", true);
        });

        assertTrue(exception.getMessage().contains("не найден"),
                "Сообщение об ошибке должно содержать 'не найден'");

        System.out.println("✓ Тест 6 пройден: корректно обрабатывается отсутствие файла");
    }

    @Test
    @DisplayName("Тест 7: Проверка всех полей сотрудников")
    @Order(7)
    void testAllEmployeeFields() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        for (Employee emp : employees) {
            // Проверяем, что все поля заполнены
            assertTrue(emp.getId() > 0, "ID должен быть положительным");
            assertNotNull(emp.getName(), "Имя не должно быть null");
            assertFalse(emp.getName().isEmpty(), "Имя не должно быть пустым");
            assertNotNull(emp.getGender(), "Пол не должен быть null");
            assertNotNull(emp.getDepartment(), "Подразделение не должно быть null");
            assertTrue(emp.getSalary() > 0, "Зарплата должна быть положительной");
            assertNotNull(emp.getBirthDate(), "Дата рождения не должна быть null");
        }

        System.out.println("✓ Тест 7 пройден: все поля сотрудников заполнены корректно");
    }

    @Test
    @DisplayName("Тест 8: Проверка формата даты рождения")
    @Order(8)
    void testBirthDateFormat() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        for (Employee emp : employees) {
            String birthDateStr = emp.getBirthDate().toString();
            // Проверяем формат yyyy-MM-dd
            assertTrue(birthDateStr.matches("\\d{4}-\\d{2}-\\d{2}"),
                    "Дата должна быть в формате yyyy-MM-dd");
        }

        System.out.println("✓ Тест 8 пройден: формат даты корректный");
    }

    @Test
    @DisplayName("Тест 9: Проверка названий подразделений")
    @Order(9)
    void testDepartmentNames() throws Exception {
        List<Employee> employees = loader.loadEmployees("test_employees.csv", true);

        // Проверяем, что названия подразделений соответствуют ожидаемым
        assertEquals("IT", employees.get(0).getDepartment().getName());
        assertEquals("HR", employees.get(1).getDepartment().getName());
        assertEquals("IT", employees.get(2).getDepartment().getName());
        assertEquals("Finance", employees.get(3).getDepartment().getName());
        assertEquals("IT", employees.get(4).getDepartment().getName());

        System.out.println("✓ Тест 9 пройден: названия подразделений корректны");
    }

    @Test
    @DisplayName("Тест 10: Проверка работы с реальным файлом")
    @Order(10)
    void testRealFileLoading() throws Exception {
        // Пытаемся загрузить реальный файл
        List<Employee> employees = loader.loadEmployees("foreign_names.csv", true);

        assertNotNull(employees, "Список не должен быть null");
        assertTrue(employees.size() > 0, "Реальный файл должен содержать данные");

        System.out.println("✓ Тест 10 пройден: реальный файл загружен, найдено " + employees.size() + " записей");
    }
}