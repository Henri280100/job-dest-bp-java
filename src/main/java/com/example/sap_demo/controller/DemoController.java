package com.example.sap_demo.controller;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.sap_demo.service.BusinessPartnerService;
import com.example.sap_demo.service.DestinationService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class DemoController {

    private final BusinessPartnerService businessPartnerService;
    private final DestinationService destinationService;

    // public DemoController(BusinessPartnerService businessPartnerService,
    // DestinationService destinationService) {
    // this.businessPartnerService = businessPartnerService;
    // this.destinationService = destinationService;
    // }

    @GetMapping("/health")
    public Map<String, Object> getHealth() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("time", Instant.now().toString());
        result.put("message", "App is running successfully on BTP");
        return result;
    }

    /**
     * Endpoint called to Job Scheduler
     * Later this will also call BP via Destination
     */
    @PostMapping("/job/run")
    public ResponseEntity<Map<String, Object>> runJob(
            @RequestParam(defaultValue = "S4HANA") String destinationName) {

        Map<String, Object> result = new HashMap<>();
        result.put("status", "SUCCESS");
        result.put("triggeredAt", Instant.now().toString());

        try {
            List<?> partners = businessPartnerService.getTop(destinationName, 5);
            result.put("count", partners.size());
            result.put("businessPartners", partners);
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/business-partners")
    public ResponseEntity<?> getBusinessPartners(
            @RequestParam(defaultValue = "S4HANA") @NonNull String destination,
            @RequestParam(defaultValue = "5") int top) {
        try {
            return ResponseEntity.ok(businessPartnerService.getTop(destination, top));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/destination/{name}")
    public Map<String, Object> inspectDestination(@PathVariable String name) {
        return destinationService.inspectDestination(name);
    }

    @GetMapping("/destination/{name}/call")
    public Map<String, Object> callDestination(@PathVariable String name,
            @RequestParam(defaultValue = "/") String path) {
        return destinationService.callDestination(name, path);
    }

}
