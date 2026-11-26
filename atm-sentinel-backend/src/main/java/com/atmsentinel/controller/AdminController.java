
package com.atmsentinel.controller;

import com.atmsentinel.dto.request.*;
import com.atmsentinel.security.TokenService;
import com.atmsentinel.service.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService a;
    private final TransactionService t;

    public AdminController(
            AdminService a,
            TransactionService t) {

        this.a = a;
        this.t = t;
    }

    private long id(HttpServletRequest r) {
        return ((TokenService.Principal)
                r.getAttribute("principal")).id();
    }

    @GetMapping("/dashboard")
    public Object dashboard() {
        return a.dashboard();
    }

    @GetMapping("/customers")
    public Object customers() {
        return a.customers();
    }

    @PatchMapping("/customers/{id}/status")
    public Object customerStatus(
            @PathVariable long id,
            @RequestBody StatusUpdateRequest r) {

        a.customerStatus(id, r.status());

        return java.util.Map.of(
                "message", "Customer status updated");
    }

    @GetMapping("/transactions")
    public Object transactions() {
        return a.transactions();
    }

    @GetMapping("/fraud-alerts")
    public Object fraud() {
        return a.fraud();
    }

    @PatchMapping("/fraud-alerts/{id}")
    public Object fraudStatus(
            @PathVariable long id,
            @RequestBody StatusUpdateRequest r) {

        a.fraudStatus(id, r.status());

        return java.util.Map.of(
                "message", "Alert updated");
    }

    @GetMapping("/failure-events")
    public Object failures() {
        return a.failures();
    }

    @GetMapping("/audit-logs")
    public Object audit() {
        return a.audit();
    }

    @PostMapping("/atm-refills")
    public Object refill(
            @Valid @RequestBody RefillRequest r,
            HttpServletRequest q) {

        return t.refill(
                id(q),
                r.atmId(),
                r.amount(),
                r.idempotencyKey()
        );
    }

    // ADMIN REPORTS
    @GetMapping("/reports")
    public Object reports() {
        return a.reports();
    }
}
