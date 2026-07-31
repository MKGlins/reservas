package com.coworking.reservas.exception;

public class ErroDeNegocioException extends RuntimeException{

    public ErroDeNegocioException(String message){
        super(message);
    }
}
