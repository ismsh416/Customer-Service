package com.ijsolutions.Customer_Service.exception

import groovy.util.logging.Slf4j
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.TypeMismatchException
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler


@Slf4j
@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException)
    ResponseEntity<Map> handleNotFoundException(NotFoundException ex, HttpServletRequest request) {
        Map<String, Object> errorBody = [
                timestamp: new Date(),
                status   : HttpStatus.NOT_FOUND.value(),
                error    : ex.message,
                message  : ex.message,
                path     : request.requestURI
        ]
        return new ResponseEntity<>(errorBody, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler([HttpMessageNotReadableException, TypeMismatchException])
    ResponseEntity<Map> handleBadRequest(Exception ex, HttpServletRequest request) {
        buildResponse(HttpStatus.BAD_REQUEST, 'Invalid request', request)
    }

    @ExceptionHandler(Exception)
    ResponseEntity<Map> handleGenericException(Exception ex, HttpServletRequest request) {
        // Spring MVC exceptions (validation, unknown path, wrong method) carry their own status
        if (ex instanceof ErrorResponse) {
            return buildResponse(ex.statusCode, ex.body.detail, request)
        }
        log.error('Unexpected error', ex)
        buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, 'Unexpected error', request)
    }

    private static ResponseEntity<Map> buildResponse(HttpStatusCode status, String message, HttpServletRequest request) {
        Map<String, Object> errorBody = [
                timestamp: new Date(),
                status   : status.value(),
                error    : HttpStatus.valueOf(status.value()).reasonPhrase,
                message  : message,
                path     : request.requestURI
        ]
        new ResponseEntity<Map>(errorBody, status)
    }
}
