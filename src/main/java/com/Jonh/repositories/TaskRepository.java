package com.Jonh.repositories;

import com.Jonh.models.Task;
import com.Jonh.models.Task.Priority;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@ApplicationScoped
public class TaskRepository {
    private final Map<Long, Task> data = new LinkedHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    @PostConstruct
    void seed() {
        create(new Task(null, 1L, "Definir requerimientos", Priority.HIGH, LocalDate.now().plusDays(1), false, "Pantallas principales"));
        create(new Task(null, 1L, "Diseño UI", Priority.MEDIUM, LocalDate.now().plusDays(3), false, null));
        create(new Task(null, 2L, "Revisar catálogo", Priority.MEDIUM, LocalDate.now().minusDays(1), false, "Actualizar imágenes"));
        create(new Task(null, 2L, "Armar carrito", Priority.HIGH, LocalDate.now().plusDays(7), false, null));
        create(new Task(null, 3L, "Escribir resumen", Priority.LOW, LocalDate.now().minusDays(2), true, null));
    }

    public List<Task> findByProject(Long projectId) {
        return data.values().stream().filter(t -> Objects.equals(t.getProjectId(), projectId)).collect(Collectors.toList());
    }

    public Optional<Task> findById(Long id) { return Optional.ofNullable(data.get(id)); }

    public Task create(Task t) { t.setId(seq.incrementAndGet()); data.put(t.getId(), t); return t; }

    public Task update(Task t) { data.put(t.getId(), t); return t; }

    public void delete(Long id) { data.remove(id); }

    public long countOpen(Long projectId) { return findByProject(projectId).stream().filter(t -> !t.isDone()).count(); }

    public long countDone(Long projectId) { return findByProject(projectId).stream().filter(Task::isDone).count(); }

    public List<Task> filterByPriority(Long projectId, Priority priority) {
        return findByProject(projectId).stream()
                .filter(t -> priority == null || t.getPriority() == priority)
                .collect(Collectors.toList());
    }
}
