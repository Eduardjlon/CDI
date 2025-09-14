package com.Jonh.validators;

import com.Jonh.services.TaskService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;
import jakarta.inject.Inject;

import java.time.LocalDate;

@FacesValidator(value = "dueDateValidator", managed = true)
@ApplicationScoped
public class DueDateValidator implements Validator<LocalDate> {

    @Inject
    private TaskService taskService;

    @Override
    public void validate(FacesContext context, UIComponent component, LocalDate value) throws ValidatorException {
        if (value == null) return;
        if (!taskService.isDueDateValid(value)) {
            FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Fecha inválida", "La fecha no puede ser en el pasado");
            throw new ValidatorException(msg);
        }
    }
}
