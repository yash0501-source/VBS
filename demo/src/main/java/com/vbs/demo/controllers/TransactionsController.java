package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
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
    TransactionRepo transactionRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newbalance = user.getBalance() + obj.getAmount();
        user.setBalance(newbalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newbalance);
        t.setDescription("Rs " + obj.getAmount() + "Deposited Successfully");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Deposit Successfully";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newbalance = user.getBalance() - obj.getAmount();
        if(newbalance<0) {
            return "Insufficent Balance";
        }
        user.setBalance(newbalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newbalance);
        t.setDescription("Rs " + obj.getAmount() + "Withdrawal Successfully");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Withdrawal Successfully";
    }
    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec==null) return "Receiver not found";
        if(obj.getAmount()<1) return "Invalid Amount";
        if(sender.getId()== rec.getId()) return "Self transfer not allowed";
        double sbalance = sender.getBalance()- obj.getAmount();
        if(sbalance<0) return "Insufficient Balance";
        sender.setBalance(sbalance);
        rec.setBalance(rec.getBalance()+obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);
        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs "+-obj.getAmount()+"is sent to "+obj.getUsername());
        t1.setUserId(sender.getId());
        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("Rs "+obj.getAmount()+"received from "+sender.getUsername());
        t2.setUserId(rec.getId());
        transactionRepo.save(t1);
        transactionRepo.save(t2);
        return "Tranfer completed successfully";

    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id )
    {
        return transactionRepo.findAllByUserId(id);
    }
}
