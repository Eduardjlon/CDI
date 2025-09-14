package com.Jonh.controllers;

import com.Jonh.models.Project;
import com.Jonh.models.Task;
import com.Jonh.services.ProjectService;
import com.Jonh.services.TaskService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.PrimeFaces;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import java.io.Serializable;
import java.util.List;

@Named("projectController")
@SessionScoped
public class ProjectController implements Serializable {

    @Inject
    private ProjectService projectService;

    @Inject
    private TaskService taskService;

    // Filters
    private String searchTerm;
    private Project.Status filterStatus;

    // Editor
    private Project editing = new Project();
    private boolean editMode = false;

    // Selection
    private Project selected;

    public List<Project> getProjects() {
        return projectService.list(searchTerm, filterStatus);
    }

    public void openNew() {
        editing = new Project();
        editing.setStatus(Project.Status.ACTIVE);
        editMode = false;
        PrimeFaces.current().executeScript("PF('dlgProject').show()");
    }

    public void openEdit(Project p) {
        editing = new Project(p.getId(), p.getName(), p.getOwner(), p.getStatus(), p.getCreatedAt(), p.getDescription());
        editMode = true;
        PrimeFaces.current().executeScript("PF('dlgProject').show()");
    }

    public void save() {
        if (editing.getName() == null || editing.getName().isBlank() ||
                editing.getOwner() == null || editing.getOwner().isBlank()) {
            return;
        }

        projectService.save(editing);

        // Actualiza tabla y growl, cierra diálogo
        PrimeFaces.current().ajax().update("form:tblProjects form:growl");
        PrimeFaces.current().executeScript("PF('dlgProject').hide()");

        // Mensaje para <p:growl>
        FacesMessage msg = new FacesMessage(
                FacesMessage.SEVERITY_INFO,
                (editMode ? "Proyecto actualizado" : "Proyecto creado"),
                editing.getName()
        );
        FacesContext.getCurrentInstance().addMessage(null, msg);

        // resetea el modo edición si era nuevo
        editMode = false;
    }

    public void delete(Project p) {
        projectService.delete(p.getId());
        if (selected != null && selected.getId().equals(p.getId())) {
            selected = null;
        }
        PrimeFaces.current().ajax().update("form:tblProjects form:growl tasksForm");
    }

    // Tasks helpers
    public List<Task> getTasksOfSelected(Task.Priority priority) {
        return selected == null ? java.util.Collections.emptyList() : taskService.listByProject(selected.getId(), priority);
    }

    public boolean isOverdue(Task t) {
        return !t.isDone() && t.getDueDate() != null && t.getDueDate().isBefore(java.time.LocalDate.now());
    }

    // getters/setters
    public String getSearchTerm() { return searchTerm; }
    public void setSearchTerm(String searchTerm) { this.searchTerm = searchTerm; }
    public Project.Status getFilterStatus() { return filterStatus; }
    public void setFilterStatus(Project.Status filterStatus) { this.filterStatus = filterStatus; }
    public Project getEditing() { return editing; }
    public void setEditing(Project editing) { this.editing = editing; }
    public boolean isEditMode() { return editMode; }
    public Project getSelected() { return selected; }
    public void setSelected(Project selected) { this.selected = selected; }

    public long getOpenCount() { return selected == null ? 0 : taskService.countOpen(selected.getId()); }
    public long getDoneCount() { return selected == null ? 0 : taskService.countDone(selected.getId()); }
}
