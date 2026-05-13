package com.ila333;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVParserBuilder;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvDataLoader {

    private static final char CSV_SEPARATOR = ';';
    // Формат даты в вашем файле: 15.05.1970 (день.месяц.год)
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public List<Employee> loadEmployees(String csvFilePath, boolean hasHeader) throws Exception {
        List<Employee> employees = new ArrayList<>();
        Map<String, Department> departmentCache = new HashMap<>();

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(csvFilePath)) {
            if (in == null) {
                throw new Exception("CSV файл не найден: " + csvFilePath);
            }

            CSVParserBuilder parserBuilder = new CSVParserBuilder()
                    .withSeparator(CSV_SEPARATOR);

            CSVReaderBuilder readerBuilder = new CSVReaderBuilder(
                    new InputStreamReader(in))
                    .withCSVParser(parserBuilder.build());

            try (CSVReader reader = readerBuilder.build()) {
                String[] nextLine;
                boolean isFirstLine = true;

                while ((nextLine = reader.readNext()) != null) {
                    // Пропускаем заголовок если нужно
                    if (isFirstLine && hasHeader) {
                        isFirstLine = false;
                        continue;
                    }
                    isFirstLine = false;

                    // Проверяем, что строка содержит достаточно полей
                    if (nextLine.length < 6) {
                        System.err.println("Пропущена некорректная строка: недостаточно полей");
                        continue;
                    }

                    try {
                        // Порядок колонок в вашем файле:
                        // 0: id
                        // 1: name
                        // 2: gender
                        // 3: BirtDate (дата рождения)
                        // 4: Division (подразделение)
                        // 5: Salary (зарплата)

                        int id = Integer.parseInt(nextLine[0].trim());
                        String name = nextLine[1].trim();
                        String gender = nextLine[2].trim();
                        String departmentName = nextLine[4].trim(); // Division - индекс 4

                        String salaryStr = nextLine[5].trim().replace(',', '.');
                        double salary = Double.parseDouble(salaryStr);

                        LocalDate birthDate = LocalDate.parse(nextLine[3].trim(), DATE_FORMATTER); // BirtDate - индекс 3

                        // Получаем или создаем подразделение
                        Department department = departmentCache.get(departmentName);
                        if (department == null) {
                            department = new Department(departmentName);
                            departmentCache.put(departmentName, department);
                        }

                        // Создаем сотрудника и добавляем в список
                        Employee employee = new Employee(id, name, gender, department, salary, birthDate);
                        employees.add(employee);

                    } catch (Exception e) {
                        System.err.println("Ошибка при парсинге строки: " + String.join(";", nextLine));
                        throw new Exception("Ошибка парсинга CSV строки", e);
                    }
                }
            }
        }

        return employees;
    }
}