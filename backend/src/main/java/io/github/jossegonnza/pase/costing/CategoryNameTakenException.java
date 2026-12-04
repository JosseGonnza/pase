package io.github.jossegonnza.pase.costing;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class CategoryNameTakenException extends ErrorResponseException {

    public CategoryNameTakenException(String name) {
        super(HttpStatus.CONFLICT, ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "There is already a category called '" + name + "'"), null);
    }
}
