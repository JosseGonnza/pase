package io.github.jossegonnza.pase.costing;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class DuplicateNameException extends ErrorResponseException {

    public DuplicateNameException(String name) {
        super(HttpStatus.CONFLICT, ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "There is already an ingredient or preparation called '" + name + "'"), null);
    }
}
