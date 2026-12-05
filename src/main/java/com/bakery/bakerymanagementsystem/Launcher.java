package com.bakery.bakerymanagementsystem;

import javafx.application.Application;

public class Launcher {
    public static void main(String[] args) {
        System.setProperty("prism.order", "sw");
        Application.launch(HelloApplication.class, args);
    }
}