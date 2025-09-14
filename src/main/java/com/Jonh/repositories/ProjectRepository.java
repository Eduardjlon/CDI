package com.Jonh.repositories;

import com.Jonh.models.Project;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProjectRepository {
    private final Map<Long, Project> data = new LinkedHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    @PostConstruct
    void seed() {
        create(new Project(null, "Prueba1", "Jonh", Project.Status.ACTIVE, LocalDateTime.now().minusDays(2), "Gestión de eventos"));
        create(new Project(null, "Prueba2", "Eduardo", Project.Status.ON_HOLD, LocalDateTime.now().minusDays(5), "Demo e-commerce"));
        create(new Project(null, "Prueba3", "Alejandra", Project.Status.DONE, LocalDateTime.now().minusDays(15), "Notas de investigación"));
    }

    public List<Project> list() { return new ArrayList<>(data.values()); }

    public Optional<Project> findById(Long id) { return Optional.ofNullable(data.get(id)); }

    public Optional<Project> findByNameIgnoreCase(String name) {
        return data.values().stream().filter(p -> p.getName().equalsIgnoreCase(name)).findFirst();
    }

    public Project create(Project p) {
        p.setId(seq.incrementAndGet());
        if (p.getCreatedAt() == null) p.setCreatedAt(LocalDateTime.now());
        data.put(p.getId(), p);
        return p;
    }

    public Project update(Project p) { data.put(p.getId(), p); return p; }

    public void delete(Long id) { data.remove(id); }

    public List<Project> search(String term, Project.Status status) {
        return data.values().stream()
                .filter(p -> term == null || term.isBlank() ||
                        p.getName().toLowerCase().contains(term.toLowerCase()) ||
                        p.getOwner().toLowerCase().contains(term.toLowerCase()))
                .filter(p -> status == null || p.getStatus() == status)
                .collect(Collectors.toList());
    }
}
