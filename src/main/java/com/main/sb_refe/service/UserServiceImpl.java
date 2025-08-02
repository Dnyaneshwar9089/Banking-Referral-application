package com.main.sb_refe.service;

import com.main.sb_refe.entites.User;
import com.main.sb_refe.entites.UserDTO;
import com.main.sb_refe.entites.UserDashBordResponse;
import com.main.sb_refe.exception.APIResponse;
import com.main.sb_refe.exception.ResourceNotFoundException;
import com.main.sb_refe.repository.RoleRepository;
import com.main.sb_refe.repository.UserRepository;
import com.main.sb_refe.response.UserResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final int REFERRAL_REWARD = 100;
    private RoleRepository roleRepository;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ModelMapper modelMapper;

    public UserServiceImpl(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public List<UserResponse> getAllUsers(Integer pageNumber, Integer pageSize, String sortUserBy, String sortOrder) {

        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc") ?
                Sort.by(sortUserBy).ascending() :
                Sort.by(sortUserBy).descending();

        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sortByAndOrder);


        Page<User> userContent=userRepository.findAll(pageDetails);
        List<User> users=userContent.getContent();

        if(users.isEmpty()){
          throw new APIResponse("user Not found");
        }

         List<UserDTO> userDTOs=  users.stream()
                 .map(us->modelMapper.map(us,UserDTO.class)).toList();


        List<UserResponse>userResponses=users.stream()
                .map(user->new UserResponse(
                        user.getUserId(),
                        user.getUserName(),
                        user.getEmail(),
                        user.getReferralCode(),
                        user.getReferredBy() != null ? modelMapper.map(user.getReferredBy(), UserDTO.class) : null,
                        user.getCredit(),
                        userContent.getNumber(),
                        userContent.getSize(),
                        userContent.getTotalElements(),
                        userContent.getTotalPages(),
                        userContent.isLast()

                )).toList();



        return userResponses;
    }

    @Override
    public List<UserResponse> getUserByName(String name) {
        List<User> users = userRepository.findByUserNameContainingIgnoreCase(name);

        List<UserResponse>userResponses=users.stream()
                .map(user->new UserResponse(
                        user.getUserId(),
                        user.getUserName(),
                        user.getEmail(),
                        user.getReferralCode(),
                        user.getReferredBy() != null ? modelMapper.map(user.getReferredBy(), UserDTO.class) : null,
                        user.getCredit()
                )).toList();

        return userResponses;
    }

    @Override
    public UserResponse getUserByUserId(Long userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new UsernameNotFoundException("user not found"));
        UserResponse userResponse=new UserResponse(
                user.getUserId(),
                user.getUserName(),
                 user.getEmail(),
                user.getReferralCode(),
                user.getReferredBy() !=null ? modelMapper.map(user.getReferredBy(),UserDTO.class):null,
                user.getCredit()
        );
        return userResponse ;
    }

    @Override
    public List<UserDTO> getUsersReferredBy(String referralCode) {
        User referrer = userRepository.findByReferralCode(referralCode).get();
        List<User> referred = referrer.getReferredUsers();
        return referred.stream()
               .map(user->modelMapper.map(user,UserDTO.class)).collect(Collectors.toList());
    }

    @Override
    public UserDashBordResponse userDashBoard(String name) {
        User user=userRepository.findByUserName(name).orElseThrow(()->new
                UsernameNotFoundException("user not found"));
        List<UserDTO> referredUsers=user.getReferredUsers().stream()
                .map(u->modelMapper.map(u,UserDTO.class)).toList();

        UserDashBordResponse userDashBordResponse=new UserDashBordResponse(
                user.getUserName(),user.getCredit(),referredUsers
        );
        return userDashBordResponse;
    }

    @Override
    public UserDTO deleteUserAccount(Long userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new UsernameNotFoundException("user not found"));
        userRepository.deleteById(userId);
        UserDTO userDTO=modelMapper.map(user,UserDTO.class);

        return userDTO ;
    }

    @Override
    public String transferCredits(Long senderId, Long receiverId, double amount) {
        User senderUser=userRepository.findById(senderId).orElseThrow(()->new UsernameNotFoundException("user Not Found"));
        User receiveUser=userRepository.findById(receiverId).orElseThrow(()->new ResourceNotFoundException("user Not found"));
        if(amount<0)
            return "Enter Valid Input";

        if(amount>senderUser.getCredit())
                return "Insufficient Balance";

        senderUser.setCredit(senderUser.getCredit()-amount);
        receiveUser.setCredit(receiveUser.getCredit()+amount);
        userRepository.save(senderUser);
        userRepository.save(receiveUser);
        return amount + " transfer successfully";
    }


}

