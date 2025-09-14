package com.Jonh.controllers;

import com.Jonh.models.Task;
import com.Jonh.services.TaskService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.PrimeFaces;

import java.io.Serializable;
import java.time.LocalDate;

@Named("taskController")
@SessionScoped
public class TaskController implements Serializable {

    @Inject
    private TaskService service;

    private Task editing = new Task();
    private boolean editMode = false;
    private Task.Priority filterPriority;

    private Long currentProjectId; // set from fragment attribute

    public void setProjectContext(Long projectId) {
        this.currentProjectId = projectId;
    }

    public java.util.List<Task> getTasks() {
        if (currentProjectId == null) return java.util.Collections.emptyList();
        return service.listByProject(currentProjectId, filterPriority);
    }

    public void openNew() {
        editing = new Task();
        editing.setProjectId(currentProjectId);
        editing.setPriority(Task.Priority.MEDIUM);
        editing.setDueDate(LocalDate.now().plusDays(1));
        editMode = false;
        PrimeFaces.current().executeScript("PF('dlgTask').show()");
    }

    public void openEdit(Task t) {
        editing = new Task(t.getId(), t.getProjectId(), t.getTitle(), t.getPriority(), t.getDueDate(), t.isDone(), t.getNotes());
        editMode = true;
        PrimeFaces.current().executeScript("PF('dlgTask').show()");
    }

    public void save() {
        if (editing.getTitle() == null || editing.getTitle().isBlank()) return;
        if (!service.isDueDateValid(editing.getDueDate())) return;
        service.save(editing);
        PrimeFaces.current().ajax().update("tasksForm:tblTasks :growl");
        PrimeFaces.current().executeScript("PF('dlgTask').hide()");
    }

    public void toggleDone(Task t) {
        t.setDone(!t.isDone());
        service.save(t);
        PrimeFaces.current().ajax().update("tasksForm:tblTasks :growl");
    }

    public void delete(Task t) {
        service.delete(t.getId());
        PrimeFaces.current().ajax().update("tasksForm:tblTasks :growl");
    }

    public boolean isOverdue(Task t) {
        return !t.isDone() && t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now());
    }

    public Task getEditing() { return editing; }
    public boolean isEditMode() { return editMode; }
    public Task.Priority getFilterPriority() { return filterPriority; }
    public void setFilterPriority(Task.Priority filterPriority) { this.filterPriority = filterPriority; }
}
