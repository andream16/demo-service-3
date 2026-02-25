package com.example.taskclient;

import com.example.taskclient.v2.api.DefaultApi;
import com.example.taskclient.v2.invoker.ApiClient;
import com.example.taskclient.v2.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;

/**
 * Demonstrates calling every v2 Task API endpoint in sequence:
 * 1. Create a task
 * 2. Get it by ID
 * 3. List tasks by status
 * 4. Update the task (PATCH)
 * 5. Delete the task
 * 6. List again to confirm deletion
 */
@Component
public class TaskApiDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(TaskApiDemoRunner.class);

    @Value("${task.api.base-url}")
    private String baseUrl;

    @Override
    public void run(String... args) {
        log.info("=== Task API v2 Client Demo ===");
        log.info("Target: {}", baseUrl);

        ApiClient apiClient = new ApiClient(WebClient.builder().build());
        apiClient.setBasePath(baseUrl);
        DefaultApi api = new DefaultApi(apiClient);

        // 1. Create
        log.info("\n--- Step 1: Create a task ---");
        CreateTaskRequest createReq = new CreateTaskRequest()
                .name("Buy groceries")
                .summary("Milk, eggs, bread")
                .priority(TaskPriority.MEDIUM);
        TaskResponse createResp = api.createTask(createReq).block();
        Task created = createResp.getData();
        log.info("Created: id={}, name='{}', status={}, priority={}",
                created.getId(), created.getName(), created.getStatus(), created.getPriority());

        UUID taskId = created.getId();

        // 2. Get by ID
        log.info("\n--- Step 2: Get task by ID ---");
        TaskResponse getResp = api.getTask(taskId).block();
        Task fetched = getResp.getData();
        log.info("Fetched: id={}, name='{}', summary='{}'",
                fetched.getId(), fetched.getName(), fetched.getSummary());

        // 3. List by status
        log.info("\n--- Step 3: List tasks by status (PENDING) ---");
        TaskListResponse listResp = api.listTasks(TaskStatus.PENDING).block();
        List<Task> tasks = listResp.getData();
        log.info("Total PENDING tasks: {}", tasks.size());
        tasks.forEach(t -> log.info("  - [{}] {} (status={}, priority={})",
                t.getId(), t.getName(), t.getStatus(), t.getPriority()));

        // 4. Update (PATCH)
        log.info("\n--- Step 4: Update the task ---");
        UpdateTaskRequest updateReq = new UpdateTaskRequest()
                .name("Buy groceries (updated)")
                .summary("Milk, eggs, bread, butter")
                .status(TaskStatus.DONE)
                .priority(TaskPriority.HIGH);
        TaskResponse updateResp = api.updateTask(taskId, updateReq).block();
        Task updated = updateResp.getData();
        log.info("Updated: id={}, name='{}', status={}, priority={}",
                updated.getId(), updated.getName(), updated.getStatus(), updated.getPriority());

        // 5. Delete
        log.info("\n--- Step 5: Delete the task ---");
        api.deleteTask(taskId).block();
        log.info("Deleted task id={}", taskId);

        // 6. List again
        log.info("\n--- Step 6: List tasks after deletion ---");
        TaskListResponse remainingResp = api.listTasks(TaskStatus.DONE).block();
        List<Task> remaining = remainingResp.getData();
        log.info("Remaining DONE tasks: {}", remaining.size());
        remaining.forEach(t -> log.info("  - [{}] {}", t.getId(), t.getName()));

        log.info("\n=== Demo complete ===");
    }
}
