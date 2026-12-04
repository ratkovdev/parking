package uk.co.testdrivensolutions.parking.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.*;

@Documented
@NotBlank
@Pattern(regexp = VehicleRegistrationValidation.REGEXP)
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface VehicleRegistrationValidation {
    String REGEXP = "^[A-HJ-PR-Y]{2}[0-9]{2}[A-HJ-PR-Y]{3}$";

    String message() default "must be 1-10 letters, digits or spaces";

}
