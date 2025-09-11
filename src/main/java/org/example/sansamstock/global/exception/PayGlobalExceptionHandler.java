package org.example.sansamstock.global.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PayGlobalExceptionHandler {

    public record ApiError(String code, String message){
        public static ApiError of(String code, String message){
            return new ApiError(code, message);
        }
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiError> handleCustom (CustomException e) {
        HttpStatus status = toStatus(e.getErrorCode());
        return ResponseEntity.status(status)
                .body(ApiError.of(e.getErrorCode().name(), e.getMessage()));
    }

    private HttpStatus toStatus(ErrorCode code) {
        return switch (code) {
            // 400
            case ORDER_NOT_CANCELABLE, OUTBOX_PAYLOAD_PARSE_ERROR
                    -> HttpStatus.BAD_REQUEST;

            // 404
            case PRODUCT_NOT_FOUND, CANNOT_FIND_FILE_IMAGE
                    -> HttpStatus.NOT_FOUND;

            // 409
            case NOT_ENOUGH_STOCK, NO_ITEM, ZERO_STOCK, ORDER_ALREADY_FINISHED
                    -> HttpStatus.CONFLICT;


            // 500
            case INTERNAL_SERVER_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
