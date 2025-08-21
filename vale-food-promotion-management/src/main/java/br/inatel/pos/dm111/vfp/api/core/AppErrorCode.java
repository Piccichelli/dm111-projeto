package br.inatel.pos.dm111.vfp.api.core;

import org.springframework.http.HttpStatus;

public enum AppErrorCode {

    CONFLICTED_USER_EMAIL("user.email.conflicted", "Provided email is already in use.", HttpStatus.CONFLICT.value()),
    USER_NOT_FOUND("user.not.found", "User was not found.", 404),
    RESTAURANT_NOT_FOUND("restaurant.not.found", "Restaurant was not found.", 404),
    CONFLICTED_RESTAURANT_NAME("restaurant.name.conflicted", "Provided name is already in use.", HttpStatus.CONFLICT.value()),
    INVALID_USER_TYPE("user.type.invalid", "Provided user is no supported for the current operation.", 403),
    INVALID_USER_CREDENTIALS("user.credentials.invalid", "Provided credentials are not valid.", HttpStatus.FORBIDDEN.value()),
    OPERATION_NOT_SUPPORTED("operation.not.supported", "Operation is not supported for this user", HttpStatus.FORBIDDEN.value()),
    PROMOTION_NOT_FOUND("promotion.not.found", "Promotion was not found", 404),

    INTERNAL_DATABASE_COMMUNICATION_ERROR("internal.error", "Failure to communicate with repository.", 500);

    private String code;
    private String message;
    int status;


    AppErrorCode(String code, String message, int status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
