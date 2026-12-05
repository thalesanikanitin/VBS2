package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.Login;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionsRepo transactionsRepo;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userRepo.save(user);
        return "Successfully Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody Login u) {
        User user = userRepo.findByUsername(u.getUsername());
        if(user == null) return "User not found";
        if(!u.getPassword().equals(user.getPassword())) return "Password Incorrect";
        if(!u.getRole().equals(user.getRole())) return "Role Incorrect";
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id) {
        User user = userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto u) {
        User user1 =  userRepo.findById(u.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if(u.getKey().equalsIgnoreCase("name")) {
            if(user1.getName().equalsIgnoreCase(u.getValue())) return "Same name cannot be used";
            user1.setName(u.getValue());
        } else if(u.getKey().equalsIgnoreCase("password")) {
            if(user1.getPassword().equals(u.getValue())) return "Same password cannot be used";
            user1.setPassword(u.getValue());
        } else if(u.getKey().equalsIgnoreCase("email")) {
            if(user1.getEmail().equalsIgnoreCase(u.getValue())) return "Same email cannot be used";

            User user2 =  userRepo.findByEmail(u.getValue());
            if(user2 != null) return "Email already exists";

            user1.setEmail(u.getValue());
        }

        userRepo.save(user1);
        return "Updated Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId) {
        History history = new History();
        history.setDescription("Admin "+adminId+" added "+user.getUsername());
        historyRepo.save(history);
        userRepo.save(user);

        Transactions transaction = new Transactions();
        transaction.setAmount(user.getBalance());
        transaction.setCurrBalance(user.getBalance());
        transaction.setDescription("Rs. "+user.getBalance()+" Deposited Successful");
        transaction.setUserId(user.getId());

        transactionsRepo.save(transaction);
        return "User Added Successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order) {
        Sort sort;
        if(order.equalsIgnoreCase("desc")) sort = Sort.by(sortBy).descending();
        else sort = Sort.by(sortBy).ascending();

        return userRepo.findAllByRole("customer", sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword) {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword, "customer");
    }

    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId, @PathVariable int adminId) {
        User  user = userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance() > 0) return "Please empty account to delete";

        History history = new History();
        history.setDescription("Admin "+adminId+" deleted User "+user.getUsername());
        historyRepo.save(history);
        userRepo.delete(user);

        return "User Deleted Successfully";
    }

    @GetMapping("/histories")
    public List<History> giveHistories() { return historyRepo.findAll(); }
}