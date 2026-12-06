package com.kate.neways.account;

class EmailAlreadyUsedException extends RuntimeException {

    EmailAlreadyUsedException() {
        super("An account with this email already exists");
    }
}
