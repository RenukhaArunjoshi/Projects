package com.employee;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {

    public static List<String[]> readCSV() throws IOException {

        String filePath = "src/main/resources/EmployeeTestData.csv";

        List<String[]> employeeData = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(filePath))) {

            String line;

            // Skip the header
            reader.readLine();

            // Read each employee record
            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 4) {
                    throw new IOException("Invalid CSV row: " + line);
                }

                employeeData.add(data);
            }
        }

        return employeeData;
    }
}