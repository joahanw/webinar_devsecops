package com.webinar.customer_service.exception;

import com.webinar.customer_service.constant.SystemConstant;
import com.webinar.customer_service.dto.CommonStatus;
import com.webinar.customer_service.dto.GenericResponse;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> violations = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                violations.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(
                new GenericResponse<>(
                        CommonStatus.FAILED.name(),
                        createProblemDetail(HttpStatus.BAD_REQUEST,
                                SystemConstant.Validation.TITLE_400,
                                SystemConstant.Validation.MESSAGE_400,
                                violations
                        )
                )
        );
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<GenericResponse<ProblemDetail>> handleCustomException(CustomException ex){
        return ResponseEntity.status(ex.getStatus())
                .body(new GenericResponse<>(
                        CommonStatus.FAILED.name(),
                        createProblemDetail(ex.getStatus(), ex.getTitle(), ex.getMessage(), null)
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponse<ProblemDetail>> handleException(Exception ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new GenericResponse<>(
                        CommonStatus.FAILED.name(),
                        createProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                                SystemConstant.Server.TITLE_500,
                                SystemConstant.Server.MESSAGE_500,
                                null)
                ));
    }

    private ProblemDetail createProblemDetail(HttpStatus httpStatus,
                                              String title, String detail,
                                              Map<String, String> violations) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(httpStatus, detail);
        problemDetail.setTitle(title);
        if (violations != null) {
            problemDetail.setProperty("violations", violations);
        }
        return problemDetail;
    }
}