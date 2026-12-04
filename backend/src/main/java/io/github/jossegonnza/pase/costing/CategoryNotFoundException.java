package io.github.jossegonnza.pase.costing;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class CategoryNotFoundException extends ErrorResponseException {

    public CategoryNotFoundException(long id) {
        super(HttpStatus.NOT_FOUND, ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "There is no category with id " + id), null);
    }
}
