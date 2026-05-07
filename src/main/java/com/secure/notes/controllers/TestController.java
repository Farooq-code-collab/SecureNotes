package com.secure.notes.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/hello")
    public String hello(){
        System.out.println("THIS IS THE REAL CONTROLLER");
        int x= 10;
        return "hi";
    }
}
