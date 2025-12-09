package com.exchange.common;

/**
 * 交易所自定义异常
 */
public class ExchangeException extends RuntimeException {

    private Integer code;
    private String message;

    public ExchangeException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public ExchangeException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ExchangeException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
