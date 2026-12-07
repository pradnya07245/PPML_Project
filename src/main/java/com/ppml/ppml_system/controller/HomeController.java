package com.ppml.ppml_system.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


    @RestController
    public class HomeController {

        @GetMapping("/")
        public String home() {
            return "PPML Privacy-Preserving ML System is Running!";
        }
    }

