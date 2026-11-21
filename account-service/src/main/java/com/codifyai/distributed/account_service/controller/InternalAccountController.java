package com.codifyai.distributed.account_service.controller;

import com.codifyai.distributed.account_service.mapper.UserMapper;
import com.codifyai.distributed.account_service.repository.UserRepository;
import com.codifyai.distributed.account_service.service.SubscriptionService;
import com.codifyai.distributed.common_lib.dto.PlanDto;
import com.codifyai.distributed.common_lib.dto.UserDto;
import com.codifyai.distributed.common_lib.error.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class InternalAccountController {

    private final UserRepository userRepository;
    private  final UserMapper userMapper;
    private final SubscriptionService subscriptionService;

    @GetMapping("/user/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(userMapper::toUserDto)
                .orElseThrow(()->new ResourceNotFoundException("User", id.toString()));
    }

    @GetMapping("/users/by-email")
    public Optional<UserDto> getUserByEmail(@RequestParam String email) {
        return userRepository.findByUsernameIgnoreCase(email)
                .map(userMapper::toUserDto);
    }

    @GetMapping("/billing/current-plan")
    public PlanDto getCurrentSubscriptionPlan() {
        return subscriptionService.getCurrentSubscriptionPlanByUser();
    }
}
