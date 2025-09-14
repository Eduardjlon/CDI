package com.Jonh.validators;

import com.Jonh.services.ProjectService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;
import jakarta.inject.Inject;

@FacesValidator(value = "uniqueProjectNameValidator", managed = true)
@ApplicationScoped
public class UniqueProjectNameValidator implements Validator<String> {

    @Inject
    private ProjectService service;

    @Override
    public void validate(FacesContext context, UIComponent component, String value) throws ValidatorException {
        if (value == null || value.isBlank()) return;
        Long ignoreId = (Long) component.getAttributes().get("ignoreId");
        boolean unique = service.isNameUnique(value.trim(), ignoreId);
        if (!unique) {
            FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nombre de proyecto ya existe", "Debe ser único");
            throw new ValidatorException(msg);
        }
    }
}
