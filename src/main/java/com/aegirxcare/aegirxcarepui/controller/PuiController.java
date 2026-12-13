package com.aegirxcare.aegirxcarepui.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pui")
public class PuiController {

    public record PuiStatusResponse(String service, String status) {}

    public record PuiHealthResponse(String status, String service) {}

    @GetMapping({"", "/"})
    public PuiStatusResponse getStatus() {
        return new PuiStatusResponse("pui", "ready");
    }

    @GetMapping("/health")
    public PuiHealthResponse getHealth() {
        return new PuiHealthResponse("UP", "pui");
    }
}