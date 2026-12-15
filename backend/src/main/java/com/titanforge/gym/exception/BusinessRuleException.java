package com.titanforge.gym.exception;
public class BusinessRuleException extends RuntimeException {
    private final int status;
    public BusinessRuleException(int status, String safeMessage) { super(safeMessage); this.status=status; }
    public int getStatus() { return status; }
}
