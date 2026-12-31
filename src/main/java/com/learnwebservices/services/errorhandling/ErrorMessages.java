package com.learnwebservices.services.errorhandling;

final class ErrorMessages {

    private static final String HELP = "See https://www.learnwebservices.com/ for help and examples.";

    private ErrorMessages() {
    }

    static String withHelp(String message) {
        return message + " " + HELP;
    }
}
