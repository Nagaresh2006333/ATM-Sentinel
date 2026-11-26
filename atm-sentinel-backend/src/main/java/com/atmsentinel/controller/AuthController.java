package com.atmsentinel.controller;import com.atmsentinel.dto.request.*;import com.atmsentinel.service.AuthService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") public class AuthController {private final AuthService auth;public AuthController(AuthService a){auth=a;}
@PostMapping("/customer/login") public Object customer(@Valid @RequestBody CustomerLoginRequest r){return auth.customerLogin(r.cardNumber(),r.pin());}
@PostMapping("/admin/login") public Object admin(@Valid @RequestBody AdminLoginRequest r){return auth.adminLogin(r.username(),r.password());}
@PostMapping("/setup-admin") public Object setup(@Valid @RequestBody SetupAdminRequest r){return auth.setupAdmin(r.username(),r.password(),r.fullName());}}
