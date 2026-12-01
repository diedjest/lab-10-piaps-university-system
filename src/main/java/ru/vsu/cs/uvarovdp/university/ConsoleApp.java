package ru.vsu.cs.uvarovdp.university;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleApp {
    private final University university;
    private final Scanner input;
    private final PrintStream output;

    public ConsoleApp(University university, Scanner input, PrintStream output) {
        this.university = university;
        this.input = input;
        this.output = output;
    }

    public void run() {
        output.println("Университетская информационная система");
        output.println("""
                1. Просмотреть структуру университета
                2. Просмотреть сведения о сотрудниках
                3. Зарегистрировать научного сотрудника
                4. Указать часы участия в проекте
                5. Назначить преподавателю курс
                0. Завершить работу""");
        while (true) {
            try {
                switch (readLine("\nКоманда: ")) {
                    case "1" -> showStructure();
                    case "2" -> showStaff();
                    case "3" -> registerResearcher();
                    case "4" -> assignProject();
                    case "5" -> assignCourse();
                    case "0" -> {
                        output.println("Работа завершена.");
                        return;
                    }
                    default -> output.println("Выберите команду от 0 до 5.");
                }
            } catch (NoSuchElementException exception) {
                output.println("\nРабота завершена.");
                return;
            } catch (IllegalArgumentException exception) {
                output.println("Ошибка: " + exception.getMessage());
            }
        }
    }

    private void showStructure() {
        for (Faculty faculty : university.faculties()) {
            output.printf("%s. Декан: %s.%n", faculty.name(), faculty.dean().name());
            for (Institute institute : faculty.institutes()) {
                output.printf("  %s (%s)%n", institute.name(), institute.address());
            }
        }
    }

    private void showStaff() {
        output.printf("Всего сотрудников университета: %d%n", university.employeeCount());
        for (Researcher researcher : university.researchers()) {
            String role = researcher instanceof Lecturer ? "преподаватель" : "научный сотрудник";
            output.printf("%s [%s], %s, %s%n", researcher.name(), researcher.socialCode(), role, researcher.email());
            List<String> instituteNames = researcher.institutes().stream().map(Institute::name).toList();
            output.printf("  Исследования: %s. Кафедры: %s.%n", researcher.researchField(), String.join(", ", instituteNames));
            for (Participation participation : researcher.participations()) {
                Project project = participation.project();
                output.printf("  Проект: %s (%s — %s), %d ч.%n",
                        project.name(), project.startDate(), project.endDate(), participation.hours());
            }
            if (researcher instanceof Lecturer lecturer) {
                for (Course course : lecturer.courses()) {
                    output.printf("  Курс: [%d] %s, %s ч./нед.%n", course.id(), course.name(), course.weeklyHours());
                }
            }
        }
    }

    private void registerResearcher() {
        String socialCode = readLine("Социальный код: ");
        String name = readLine("Имя: ");
        String email = readLine("Электронная почта: ");
        String researchField = readLine("Область исследований: ");
        List<String> institutes = Arrays.stream(readLine("Названия кафедр через запятую: ").split(","))
                .map(String::strip).filter(value -> !value.isEmpty()).toList();
        showCourses();
        String firstCourse = readLine("Номер первого курса (Enter, если сотрудник не преподаёт): ");
        Integer courseId = firstCourse.isEmpty() ? null : parseInteger(firstCourse);
        Researcher researcher = university.registerResearcher(socialCode, name, email, researchField, institutes, courseId);
        output.println("Сотрудник зарегистрирован: " + researcher.name() + ".");
    }

    private void assignProject() {
        String socialCode = readLine("Социальный код научного сотрудника: ");
        output.println("Проекты: " + String.join(", ", university.projects().stream().map(Project::name).toList()));
        String projectName = readLine("Название проекта: ");
        int hours = parseInteger(readLine("Часы участия: "));
        Participation participation = university.assignProject(socialCode, projectName, hours);
        output.printf("Участие сохранено: %s, %d ч.%n", participation.project().name(), participation.hours());
    }

    private void assignCourse() {
        String socialCode = readLine("Социальный код преподавателя: ");
        showCourses();
        int courseId = parseInteger(readLine("Номер курса: "));
        university.assignCourse(socialCode, courseId);
        output.printf("Назначен курс [%d].%n", courseId);
    }

    private void showCourses() {
        List<String> entries = university.courses().stream()
                .map(course -> course.id() + " — " + course.name()).toList();
        output.println("Курсы: " + String.join("; ", entries));
    }

    private String readLine(String prompt) {
        output.print(prompt);
        output.flush();
        return input.nextLine().strip();
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Введите целое число.");
        }
    }

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
            new ConsoleApp(University.demo(), input, output).run();
        }
    }
}
