package com.example.todoclient;

import com.example.todoclient.v1.api.DefaultApi;
import com.example.todoclient.v1.invoker.ApiClient;
import com.example.todoclient.v1.model.CreateTodoRequest;
import com.example.todoclient.v1.model.Todo;
import com.example.todoclient.v1.model.UpdateTodoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Demonstrates calling every v1 Todo API endpoint in sequence:
 * 1. Create a todo
 * 2. Get it by ID
 * 3. List all todos
 * 4. Update the todo
 * 5. Delete the todo
 * 6. List again to confirm deletion
 */
@Component
public class TodoApiDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(TodoApiDemoRunner.class);

    @Value("${todo.api.base-url}")
    private String baseUrl;

    @Override
    public void run(String... args) {
        log.info("=== Todo API v1 Client Demo ===");
        log.info("Target: {}", baseUrl);

        ApiClient apiClient = new ApiClient(new RestTemplate());
        apiClient.setBasePath(baseUrl);
        DefaultApi api = new DefaultApi(apiClient);

        // 1. Create
        log.info("\n--- Step 1: Create a todo ---");
        CreateTodoRequest createReq = new CreateTodoRequest()
                .title("Buy groceries")
                .description("Milk, eggs, bread");
        Todo created = api.createTodo(createReq);
        log.info("Created: id={}, title='{}', completed={}", created.getId(), created.getTitle(), created.getCompleted());

        long todoId = created.getId();

        // 2. Get by ID
        log.info("\n--- Step 2: Get todo by ID ---");
        Todo fetched = api.getTodo(todoId);
        log.info("Fetched: id={}, title='{}', description='{}'", fetched.getId(), fetched.getTitle(), fetched.getDescription());

        // 3. List all
        log.info("\n--- Step 3: List all todos ---");
        List<Todo> todos = api.listTodos();
        log.info("Total todos: {}", todos.size());
        todos.forEach(t -> log.info("  - [{}] {} (completed={})", t.getId(), t.getTitle(), t.getCompleted()));

        // 4. Update
        log.info("\n--- Step 4: Update the todo ---");
        UpdateTodoRequest updateReq = new UpdateTodoRequest()
                .title("Buy groceries (updated)")
                .description("Milk, eggs, bread, butter")
                .completed(true);
        Todo updated = api.updateTodo(todoId, updateReq);
        log.info("Updated: id={}, title='{}', completed={}", updated.getId(), updated.getTitle(), updated.getCompleted());

        // 5. Delete
        log.info("\n--- Step 5: Delete the todo ---");
        api.deleteTodo(todoId);
        log.info("Deleted todo id={}", todoId);

        // 6. List again
        log.info("\n--- Step 6: List todos after deletion ---");
        List<Todo> remaining = api.listTodos();
        log.info("Remaining todos: {}", remaining.size());
        remaining.forEach(t -> log.info("  - [{}] {}", t.getId(), t.getTitle()));

        log.info("\n=== Demo complete ===");
    }
}
