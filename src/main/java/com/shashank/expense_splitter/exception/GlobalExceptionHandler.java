package com.shashank.expense_splitter.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.shashank.expense_splitter.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return new ErrorResponse(400, "Validation failed", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleUnreadableRequest(HttpMessageNotReadableException ex) {
        return new ErrorResponse(400, "The request is missing or has an invalid value", Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleWrongParameter(MethodArgumentTypeMismatchException ex) {
        return new ErrorResponse(400, "Invalid value for " + ex.getName(), Map.of());
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicateEmail(EmailAlreadyExistsException ex) {
        return new ErrorResponse(409, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleInvalidCredentials(InvalidCredentialsException ex) {
        return new ErrorResponse(401, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(GroupNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleGroupNotFound(GroupNotFoundException ex) {
        return new ErrorResponse(404, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(NotGroupAdminException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleNotGroupAdmin(NotGroupAdminException ex) {
        return new ErrorResponse(403, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(GroupRuleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleGroupRule(GroupRuleException ex) {
        return new ErrorResponse(409, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(InvalidExpenseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidExpense(InvalidExpenseException ex) {
        return new ErrorResponse(400, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(ExpenseNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleExpenseNotFound(ExpenseNotFoundException ex) {
        return new ErrorResponse(404, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(ExpenseAccessException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleExpenseAccess(ExpenseAccessException ex) {
        return new ErrorResponse(403, ex.getMessage(), Map.of());
    }

    @ExceptionHandler({ExpenseChangedException.class, OptimisticLockingFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleExpenseChanged(RuntimeException ex) {
        return new ErrorResponse(409, ExpenseChangedException.MESSAGE, Map.of());
    }

    @ExceptionHandler(InvalidSettlementException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidSettlement(InvalidSettlementException ex) {
        return new ErrorResponse(400, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(SettlementNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleSettlementNotFound(SettlementNotFoundException ex) {
        return new ErrorResponse(404, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(SettlementAccessException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleSettlementAccess(SettlementAccessException ex) {
        return new ErrorResponse(403, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleUserNotFound(UserNotFoundException ex) {
        return new ErrorResponse(404, ex.getMessage(), Map.of());
    }
}
