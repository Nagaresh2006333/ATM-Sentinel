package com.atmsentinel.service;
import com.atmsentinel.repository.AccountRepository;import org.springframework.stereotype.Service;
@Service public class AccountService {private final AccountRepository repo;public AccountService(AccountRepository r){repo=r;}public Object byCustomer(long id){return repo.findByCustomer(id);}}
