package io.github.jossegonnza.pase.restaurant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class RestaurantNotFoundException extends ErrorResponseException {

    public RestaurantNotFoundException(String slug) {
        super(HttpStatus.NOT_FOUND, ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "There is no restaurant called '" + slug + "'"), null);
    }
}
