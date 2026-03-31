package com.worch.exceptions;

public class VoteNotFoundException extends RuntimeException {

    public VoteNotFoundException(String message) {
        super(message);
    }
}
