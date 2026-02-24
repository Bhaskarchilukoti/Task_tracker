package org.example;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String FILE_PATH = "data.json";
    private static final List<Task> tasks = new ArrayList<>();
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public static void main(String[] args) {
        loadTasksFromFile();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\nSelect option:");
            System.out.println("1. Add Task");
            System.out.println("2. Update Task");
            System.out.println("3. Delete Task");
            System.out.println("4. Check Status");
            System.out.println("5. Mark Task as Done");
            System.out.println("0. Exit");

            String command = sc.nextLine();

            switch (command) {

                case "1":
                    System.out.print("Enter description: ");
                    addTask(sc.nextLine());
                    break;

                case "2":
                    System.out.print("Enter task ID: ");
                    String updateId = sc.nextLine();
                    System.out.print("Enter new description: ");
                    String newDesc = sc.nextLine();
                    updateTask(updateId, newDesc);
                    break;

                case "3":
                    System.out.print("Enter task ID: ");
                    deleteTask(sc.nextLine());
                    break;

                case "4":
                    statusCheck();
                    break;

                case "5":
                    System.out.print("Enter task ID: ");
                    markAsDone(sc.nextLine());
                    break;

                case "0":
                    System.out.println("Bye!");
                    return;

                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    public static void addTask(String description) {
        Task task = new Task(description);
        tasks.add(task);
        saveTasksToFile();
        System.out.println("Task added: " + task);
    }

    public static void updateTask(String idStr, String newDescription) {
        try {
            Task task = findTask(idStr);
            task.updateDescription(newDescription);
            saveTasksToFile();
            System.out.println("Task updated: " + task);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void deleteTask(String idStr) {
        try {
            Task task = findTask(idStr);
            tasks.remove(task);
            saveTasksToFile();
            System.out.println("Task deleted: ID " + task.getId());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void markAsDone(String idStr) {
        try {
            Task task = findTask(idStr);
            task.setStatus("Done");
            saveTasksToFile();
            System.out.println("Task marked as Done: " + task);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static Task findTask(String idStr) {
        int id;

        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format!");
        }

        return tasks.stream()
                .filter(task -> task.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Task not found!"));
    }

    public static void saveTasksToFile() {
        try {
            mapper.writeValue(new File(FILE_PATH), tasks);
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    public static void loadTasksFromFile() {
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            System.out.println("No existing tasks found.");
            return;
        }

        try {
            CollectionType type = mapper.getTypeFactory()
                    .constructCollectionType(List.class, Task.class);

            List<Task> loadedTasks = mapper.readValue(file, type);
            tasks.addAll(loadedTasks);

            // Restore ID counter
            int maxId = tasks.stream()
                    .mapToInt(Task::getId)
                    .max()
                    .orElse(0);

            Task.setCount(maxId + 1);

        } catch (Exception e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
    }

    public static void statusCheck() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }

        System.out.println("\nTask List:");
        for (Task task : tasks) {
            System.out.println(task);
        }
    }
}