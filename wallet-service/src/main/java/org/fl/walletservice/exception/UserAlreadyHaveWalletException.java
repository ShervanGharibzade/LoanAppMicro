package org.fl.walletservice.exception;

public class UserAlreadyHaveWalletException extends RuntimeException {
    public UserAlreadyHaveWalletException() {super("User already have a wallet");}
}
