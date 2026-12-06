package com.carrental.exception;


/** Нарушено бизнес-правило (занятый автомобиль, неверный срок и т.п.). В REST станет 400/409. */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
