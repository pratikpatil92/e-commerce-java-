package com.v1.e_commerce.exception;

public class ApiException extends RuntimeException{

    public ApiException(String message){
        super(message);
    }
}
