
package com.application.auth_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class CountryRestrictedException extends RuntimeException {

    public CountryRestrictedException(String message) {
        super(message);
    }
}
