package com.example.insurance.controller;

import com.example.insurance.dto.common.MessageResponse;
import com.example.insurance.dto.core.CoreEventRequest;
import com.example.insurance.service.CoreMockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/core-mock")
@RequiredArgsConstructor
public class CoreMockController {

    private final CoreMockService coreMockService;

    @PostMapping("/evento")
    public ResponseEntity<MessageResponse> registerEvent(@Valid @RequestBody CoreEventRequest request) {
        coreMockService.logInboundEvent(request);
        return ResponseEntity.ok(new MessageResponse("CORE event logged successfully"));
    }
}
