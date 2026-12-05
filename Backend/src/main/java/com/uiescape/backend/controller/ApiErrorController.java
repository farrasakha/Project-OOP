package com.uiescape.backend.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/error")
public class ApiErrorController implements ErrorController {

    @RequestMapping
    public ResponseEntity<?> handleError(
            HttpServletRequest request
    ) {

        Object statusAttribute = request.getAttribute(
                RequestDispatcher.ERROR_STATUS_CODE
        );

        int status = statusAttribute instanceof Integer code
                ? code
                : 500;

        if (status < 400 || status > 599) {
            status = 500;
        }

        return ResponseEntity
                .status(status)
                .body(Map.of(
                        "error",
                        ApiExceptionHandler.messageForStatus(status)
                ));
    }
}