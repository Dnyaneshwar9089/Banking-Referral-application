package com.main.sb_refe.controller;
import com.main.sb_refe.config.AppConst;
import com.main.sb_refe.entites.TransferCredit;
import com.main.sb_refe.entites.UserDTO;
import com.main.sb_refe.entites.UserDashBordResponse;
import com.main.sb_refe.response.UserResponse;
import com.main.sb_refe.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;


    @GetMapping("/get-users")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestParam(value = "pageNumber" , defaultValue = AppConst.PAGE_NUMBER , required = false) Integer pageNumber,
            @RequestParam(value = "pageSize", defaultValue = AppConst.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(value = "sortOrder",defaultValue = AppConst.SORT_ORDER, required = false) String sortOrder,
            @RequestParam(value = "sortBy",defaultValue = AppConst.SORT_USER_BY,required = false) String sortUserBy
    ){
        List<UserResponse> userResponses=userService.getAllUsers(pageNumber,pageSize,sortUserBy,sortOrder);
        return new ResponseEntity<>(userResponses,HttpStatus.OK);
    }

    @GetMapping("/get-user/{userName}")
    public ResponseEntity<List<UserResponse>> getUserByName(@PathVariable("userName") String name){
        List<UserResponse> userResponses=userService.getUserByName(name);
        return new ResponseEntity<>(userResponses,HttpStatus.OK);
    }

    @GetMapping("/get-userBy/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable("userId") Long userId){
        UserResponse userResponse=userService.getUserByUserId(userId);
        return new ResponseEntity<>(userResponse,HttpStatus.OK);
    }

    @GetMapping("/referred-users/{referralCode}")
    public ResponseEntity<List<UserDTO>> getUsersReferredBy(@PathVariable("referralCode") String referralCode){
        List<UserDTO> userDTOList=userService.getUsersReferredBy(referralCode);
        return new ResponseEntity<>(userDTOList,HttpStatus.OK);
    }

    @GetMapping("/dashboard/{name}")
    public ResponseEntity<UserDashBordResponse> userDashBoard(@PathVariable("name") String name){
        UserDashBordResponse userDashBordResponse=userService.userDashBoard(name);
        return new ResponseEntity<>(userDashBordResponse,HttpStatus.OK);
    }

    @DeleteMapping("/delete-user/{userId}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long userId){
         UserDTO userDTO= userService.deleteUserAccount(userId);

        return new  ResponseEntity<>(userDTO.getName() + " deleted successfully",HttpStatus.OK);
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer_credit(@RequestBody TransferCredit transferCredit){
        Long senderId=transferCredit.getSenderId();
        Long receiverId=transferCredit.getReceiverId();
        double amount=transferCredit.getAmount();
         String message=userService.transferCredits(senderId,receiverId,amount);
        return new ResponseEntity<>(message,HttpStatus.OK);
    }
}
