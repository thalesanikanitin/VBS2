package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionsController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionsRepo transactionsRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions transaction = new Transactions();
        transaction.setAmount(obj.getAmount());
        transaction.setCurrBalance(newBalance);
        transaction.setDescription("Rs. "+obj.getAmount()+" Deposited Successfully");
        transaction.setUserId(user.getId());

        transactionsRepo.save(transaction);
        return "Deposited Successfully";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() - obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions transaction = new Transactions();
        transaction.setAmount(obj.getAmount());
        transaction.setCurrBalance(newBalance);
        transaction.setDescription("Rs. "+obj.getAmount()+" Withdrawal Successful");
        transaction.setUserId(user.getId());

        transactionsRepo.save(transaction);
        return "Withdrawal Successful";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj) {
        User sender = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        User receiver = userRepo.findByUsername(obj.getUsername());

        if(receiver == null) throw new RuntimeException("User not found");
        if(obj.getAmount() <= 0) throw new RuntimeException("Amount must be greater than 0");
        if(sender.getId() == receiver.getId()) throw new RuntimeException("Self Transfer Not Allowed!");

        double newBalance = sender.getBalance() - obj.getAmount();
        if(newBalance <= 0) throw new RuntimeException("Amount must be greater than 0");

        sender.setBalance(newBalance);
        receiver.setBalance(receiver.getBalance() + obj.getAmount());
        userRepo.save(sender);
        userRepo.save(receiver);

        Transactions t1  = new Transactions();
        Transactions t2  = new Transactions();

        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(newBalance);
        t1.setDescription("Rs. "+obj.getAmount()+" Sent to "+obj.getUsername());
        t1.setUserId(sender.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(newBalance);
        t2.setDescription("Rs. "+obj.getAmount()+" Received from "+sender.getUsername());
        t2.setUserId(obj.getId());

        transactionsRepo.save(t1);
        transactionsRepo.save(t2);

        return "Transferred Successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id) { return transactionsRepo.findAllByUserId(id); }
}
