package com.atmsentinel.controller;import com.atmsentinel.security.TokenService;import com.atmsentinel.service.*;import jakarta.servlet.http.HttpServletRequest;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/customers") public class CustomerController {private final CustomerService c;private final AccountService a;public CustomerController(CustomerService c,AccountService a){this.c=c;this.a=a;}
@GetMapping public Object all(){return c.all();}@GetMapping("/{id}") public Object one(@PathVariable long id){return c.one(id);}
@GetMapping("/me/accounts") public Object mine(HttpServletRequest r){return a.byCustomer(((TokenService.Principal)r.getAttribute("principal")).id());}}
