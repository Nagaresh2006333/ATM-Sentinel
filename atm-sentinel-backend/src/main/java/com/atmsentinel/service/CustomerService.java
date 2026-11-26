package com.atmsentinel.service;
import com.atmsentinel.repository.CustomerRepository;import org.springframework.stereotype.Service;
@Service public class CustomerService {private final CustomerRepository repo;public CustomerService(CustomerRepository r){repo=r;}public Object all(){return repo.findAll();}public Object one(long id){return repo.findById(id);}}
