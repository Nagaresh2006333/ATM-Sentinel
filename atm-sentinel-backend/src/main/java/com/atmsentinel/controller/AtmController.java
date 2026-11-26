package com.atmsentinel.controller;import com.atmsentinel.dto.request.*;import com.atmsentinel.service.AtmService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/atms") public class AtmController {private final AtmService s;public AtmController(AtmService s){this.s=s;}
@GetMapping public Object all(){return s.all();}@GetMapping("/{id}/components") public Object components(@PathVariable long id){return s.components(id);}
@PutMapping("/{id}/status") public Object status(@PathVariable long id,@Valid @RequestBody StatusUpdateRequest r){s.setStatus(id,r.status());return java.util.Map.of("message","ATM status updated");}
@PutMapping("/{id}/components") public Object component(@PathVariable long id,@Valid @RequestBody ComponentUpdateRequest r){s.setComponent(id,r.componentName(),r.status());return java.util.Map.of("message","Component updated");}}
