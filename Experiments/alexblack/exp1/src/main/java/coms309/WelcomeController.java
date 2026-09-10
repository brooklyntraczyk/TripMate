package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
class WelcomeController {

    private final Map<Long, Task> tasks = new HashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public WelcomeController() {
        long id = nextId.getAndIncrement();
        tasks.put(id, new Task(id, "Set up COMS 309 demo", false));
    }

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }
    
    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }

    @PostMapping("/tasks")
    public Task createTask(@RequestBody Task task) {
        long id = nextId.getAndIncrement();
        task.setId(id);
        tasks.put(id, task);
        return task;
    }
}
