package com.Jonh.services;

import com.Jonh.models.Project;
import com.Jonh.repositories.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProjectService {

    @Inject
    private ProjectRepository repo;

    public List<Project> list(String term, Project.Status status) {
        return repo.search(term, status);
    }

    public Optional<Project> findById(Long id) {
        return repo.findById(id);
    }

    public Project save(Project p) {
        // name required, owner required validated at controller/validator
        if (p.getId() == null) return repo.create(p);
        return repo.update(p);
    }

    public void delete(Long id) {
        repo.delete(id);
    }

    public boolean isNameUnique(String name, Long ignoreId) {
        return repo.findByNameIgnoreCase(name)
                .map(existing -> existing.getId().equals(ignoreId))
                .orElse(true);
    }
}
