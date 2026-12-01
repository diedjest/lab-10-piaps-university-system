package ru.vsu.cs.uvarovdp.university;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class University {
    private final List<Faculty> faculties;
    private final Map<String, Institute> institutes = new LinkedHashMap<>();
    private final Map<String, Employee> employees = new LinkedHashMap<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private final Map<String, Project> projects = new LinkedHashMap<>();

    private University(List<Faculty> faculties, List<Employee> employees, List<Course> courses, List<Project> projects) {
        this.faculties = List.copyOf(faculties);
        for (Faculty faculty : faculties) {
            for (Institute institute : faculty.institutes()) {
                if (institutes.putIfAbsent(institute.name(), institute) != null) {
                    throw new IllegalArgumentException("Названия кафедр должны быть уникальны.");
                }
            }
        }
        for (Employee employee : employees) {
            if (this.employees.putIfAbsent(employee.socialCode(), employee) != null) {
                throw new IllegalArgumentException("Социальный код уже зарегистрирован.");
            }
        }
        for (Course course : courses) {
            if (this.courses.putIfAbsent(course.id(), course) != null) {
                throw new IllegalArgumentException("Номер курса должен быть уникальным.");
            }
        }
        for (Project project : projects) {
            if (this.projects.putIfAbsent(project.name(), project) != null) {
                throw new IllegalArgumentException("Названия проектов должны быть уникальны.");
            }
        }
    }

    public List<Faculty> faculties() {
        return faculties;
    }

    public int employeeCount() {
        return employees.size();
    }

    public List<Researcher> researchers() {
        return employees.values().stream()
                .filter(Researcher.class::isInstance)
                .map(Researcher.class::cast)
                .toList();
    }

    public List<Course> courses() {
        return List.copyOf(courses.values());
    }

    public List<Project> projects() {
        return List.copyOf(projects.values());
    }

    public Researcher registerResearcher(String socialCode, String name, String email, String researchField,
                                         List<String> instituteNames, Integer firstCourseId) {
        if (employees.containsKey(socialCode)) {
            throw new IllegalArgumentException("Социальный код уже зарегистрирован.");
        }
        List<Institute> affiliations = instituteNames.stream().distinct().map(this::findInstitute).toList();
        Researcher researcher = firstCourseId == null
                ? new Researcher(socialCode, name, email, researchField, affiliations)
                : new Lecturer(socialCode, name, email, researchField, affiliations, findCourse(firstCourseId));
        employees.put(socialCode, researcher);
        return researcher;
    }

    public Participation assignProject(String socialCode, String projectName, int hours) {
        Researcher researcher = findResearcher(socialCode);
        Project project = projects.get(projectName);
        if (project == null) {
            throw new IllegalArgumentException("Проект не найден.");
        }
        return researcher.setProjectHours(project, hours);
    }

    public void assignCourse(String socialCode, int courseId) {
        Researcher researcher = findResearcher(socialCode);
        if (!(researcher instanceof Lecturer lecturer)) {
            throw new IllegalArgumentException("Учебный курс можно назначить только преподавателю.");
        }
        lecturer.assignCourse(findCourse(courseId));
    }

    private Institute findInstitute(String name) {
        Institute institute = institutes.get(name);
        if (institute == null) {
            throw new IllegalArgumentException("Кафедра не найдена: " + name);
        }
        return institute;
    }

    private Course findCourse(int courseId) {
        Course course = courses.get(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Курс с таким номером не найден.");
        }
        return course;
    }

    private Researcher findResearcher(String socialCode) {
        if (employees.get(socialCode) instanceof Researcher researcher) {
            return researcher;
        }
        throw new IllegalArgumentException("Научный сотрудник с таким кодом не найден.");
    }

    public static University demo() {
        String address = "г. Воронеж, Университетская пл., д. 1";

        Institute digitalTechnologies = new Institute(
                "Кафедра цифровых технологий", address);
        Institute informationSystems = new Institute(
                "Кафедра информационных систем", address);

        Course computationalMethods = new Course(101, "Методы вычислений", 4);
        Course interfaceDesign = new Course(
                102, "Проектирование человеко-машинного интерфейса", 2);

        Lecturer dean = new Lecturer(
                "DEMO-001", "Крыловецкий Александр Абрамович", "aakryl@cs.vsu.ru",
                "Теоретическая физика", List.of(digitalTechnologies), computationalMethods);

        Lecturer projectLead = new Lecturer(
                "DEMO-002", "Туровский Ярослав Александрович", "yaroslav_turovsk@mail.ru",
                "Человеко-машинные интерфейсы", List.of(digitalTechnologies), interfaceDesign);

        Project grant = new Project(
                "Взаимная адаптация пользователей и интерфейсов человек-компьютер (РНФ № 23-19-00664)",
                LocalDate.of(2023, 1, 1),
                LocalDate.of(2025, 12, 31));

        Faculty faculty = new Faculty(
                "Факультет компьютерных наук", dean,
                List.of(digitalTechnologies, informationSystems));

        return new University(
                List.of(faculty),
                List.of(dean, projectLead),
                List.of(computationalMethods, interfaceDesign),
                List.of(grant));
    }
}
