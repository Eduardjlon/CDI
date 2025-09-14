package com.Jonh.services;

import com.Jonh.models.Task;
import com.Jonh.repositories.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TaskService {

    @Inject
    private TaskRepository repo;

    public List<Task> listByProject(Long projectId, Task.Priority priority) {
        return priority == null ? repo.findByProject(projectId) : repo.filterByPriority(projectId, priority);
    }

    public Optional<Task> findById(Long id) { return repo.findById(id); }

    public Task save(Task t) {
        if (t.getId() == null) return repo.create(t);
        return repo.update(t);
    }

    public void delete(Long id) { repo.delete(id); }

    public boolean isDueDateValid(LocalDate dueDate) {
        return dueDate == null || !dueDate.isBefore(LocalDate.now());
    }

    public long countOpen(Long projectId) { return repo.countOpen(projectId); }
    public long countDone(Long projectId) { return repo.countDone(projectId); }
}
