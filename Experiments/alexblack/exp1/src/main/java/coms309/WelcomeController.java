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
        tasks.put(id, new Task(id, "Set up for demo 1", false));
    }

    @GetMapping("/")
    public String welcome() {
        return "Hello my name is Alex Black and this is my DEMO 1";
    }

    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to Alex Black DEMO 1: " + name;
    }

    @PostMapping("/tasks")
    public Task createTask(@RequestBody Task task) {
        long id = nextId.getAndIncrement();
        task.setId(id);
        tasks.put(id, task);
        return task;
    }
    @GetMapping("/tasks")
    public Collection<Task> listTaks(@RequestParam(required = false) Boolean done){
        if (done == null) {
            return tasks.values();
        }
        List<Task> filtered = new ArrayList<>();
        for (Task t : tasks.values()) {
            if (t.isDone() == done) {
                filtered.add(t);
            }
        }
        return filtered;
    }
    @GetMapping("/tasks/{id}")
    public Task getTask(@PathVariable long id) {
        Task task = tasks.get(id);
        if (task == null) {
            throw new RuntimeException("No task with id " + id);
        }
        return task;
    }
    @PutMapping("/tasks/{id}")
    public Task updateTask(@PathVariable long id, @RequestBody Task updatedTask) {
        if (!tasks.containsKey(id)) {
            throw new RuntimeException("No task with id " + id);
        }
        updatedTask.setId(id);
        tasks.put(id, updatedTask);
        return updatedTask;
    }

    @DeleteMapping("/tasks/{id}")
    public String deleteTask(@PathVariable long id) {
        Task removed = tasks.remove(id);
        if (removed == null) {
            throw new RuntimeException("No task with id " + id);
        }
        return "Deleted task " + id;
    }

}
