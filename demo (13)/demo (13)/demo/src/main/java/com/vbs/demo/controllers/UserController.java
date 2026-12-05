package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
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
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Successfully Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());
        if(user==null)
        {
            return "User not found";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Password Incorrect";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Role Incorrect";
        }
        return String.valueOf(user.getId());
    }
    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id){
        User user=userRepo.findById(id)
                .orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto=new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj){
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not found"));
        if(obj.getKey().equalsIgnoreCase("name")){
            if(obj.getValue().equalsIgnoreCase(user.getName())) return "Same name not allowed";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("password")){
            if(obj.getValue().equals(user.getPassword())) return "Same password not allowed";
            user.setPassword(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("email")){
            if(obj.getValue().equalsIgnoreCase(user.getEmail())) return "Same email not allowed";
            User user1=userRepo.findByEmail(obj.getValue());
            if(user1!=null) return "Email already exists";
            user.setEmail(obj.getValue());
        }
        userRepo.save(user);
        return "Updated successfully";
    }
    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User obj,@PathVariable int adminId){
        History h1=new History();
        h1.setDescription("Admin "+adminId+" Created the user "+obj.getUsername());
        historyRepo.save(h1);
        userRepo.save(obj);

        Transactions t= new Transactions();
        t.setAmount(obj.getBalance());
        t.setUserId(obj.getId());
        t.setCurrBalance(obj.getBalance());
        t.setDescription("Rs "+obj.getBalance()+" Deposited successfully");
        transactionsRepo.save(t);

        return "Added successfully";
    }
    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order){
        Sort sort;
        if(order.equalsIgnoreCase("desc")){
            sort=Sort.by(sortBy).descending();
        }
        else{
            sort=Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }
    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword){
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
    @GetMapping("/histories")
    public List<History> getHistory(){
        return historyRepo.findAll();
    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUSer(@PathVariable int userId,@PathVariable int adminId){
        User user=userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        if(user.getBalance()>0){
            return "Please empty account to delete";
        }
        History h1=new History();
        h1.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User deleted successfully";
    }
}











