package com.restaurant.util;

public class TableUnavailableException extends Exception {

    public TableUnavailableException(String msg) {
        super(msg);
    }

    public String toString() {
        return "Table Unavailable: " + getMessage();
    }
}
