package com.test.springbootmall.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.test.springbootmall.dto.MemberResponse;
import com.test.springbootmall.dto.UserDto;
import com.test.springbootmall.model.Purchase;
import com.test.springbootmall.model.User;
import com.test.springbootmall.model.UserForHibernate;
import com.test.springbootmall.service.UserService;
import com.test.springbootmall.util.ErrorMassage;
import com.test.springbootmall.util.MyOrderPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@CrossOrigin
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/members")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse registerMember(@RequestBody RegistrationRequest request) {
        return userService.registerMember(request.userName, request.phoneNumber, request.password);
    }

    @PostMapping("/members/{userId}")
    public MemberResponse renameMember(@PathVariable("userId") int userId, @RequestBody RenameRequest request) {
        return userService.renameMember(userId, request.userName);
    }

    @DeleteMapping("/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(@PathVariable("userId") int userId) {
        userService.deleteMember(userId);
    }

    public static class RegistrationRequest {
        @JsonProperty
        private String userName;
        @JsonProperty
        private String phoneNumber;
        @JsonProperty
        private String password;
    }

    public static class RenameRequest {
        @JsonProperty
        private String userName;
    }

    @GetMapping("/login")
    public ErrorMassage login(UserDto UserDto) {
        ErrorMassage ErrorMassage = userService.DoLogin(UserDto);
        return ErrorMassage;
    }
    @GetMapping("/getUserData")
    public User getUserData(UserDto UserDto) {
        User User = userService.getUserData(UserDto);
        return User;
    }
    @GetMapping("/members/{PhoneNumber}/orders")
    public MyOrderPage<Purchase> getMemberOrders(@PathVariable String PhoneNumber) {
        return userService.getMemberOrders(PhoneNumber);
    }
//    @PostMapping("/getUserDataByHibernate")
//    public UserForHibernate getUserDataByHibernate(@RequestBody UserDto UserDto) {
//        System.out.println(UserDto.getPhone_Number());
//        return userService.getUserDataByHibernate(UserDto);
//    }
    @GetMapping("/getUserDataByHibernateGet/{PhoneNumber}")
    public UserForHibernate getUserDataByHibernate(@PathVariable String PhoneNumber) {
        UserDto UserDto = new UserDto();
        UserDto.setPhone_Number(PhoneNumber);
        return userService.getUserDataByHibernate(UserDto);
    }
}
