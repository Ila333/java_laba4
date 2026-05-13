package com.ila333;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            CsvDataLoader loader = new CsvDataLoader();
            List<Employee> employees = loader.loadEmployees("foreign_names.csv", true);
            System.out.println("Loaded " + employees.size() + " employees from csv");
            if (!employees.isEmpty()) {
                System.out.println("Example first employee: " + employees.getFirst());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}