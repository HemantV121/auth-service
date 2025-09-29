package com.cts.adoptionanalyzer.api;

import com.cts.adoptionanalyzer.dto.AuthRequestDto;
import com.cts.adoptionanalyzer.dto.AuthResponseDto;
import com.cts.adoptionanalyzer.dto.UserDto;
import com.cts.adoptionanalyzer.model.UserEntity;
import com.cts.adoptionanalyzer.repository.UserRepository;
import com.cts.adoptionanalyzer.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private UserRepository userRepo;




    public AuthController(UserRepository userRepo, PasswordEncoder passwordEncoder, UserDetailsService userDetailsService, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }



    @PostMapping
    public AuthResponseDto createUser(@RequestBody UserDto userDto){
        UserEntity user = new UserEntity();
        user.setUsername(userDto.username());
        user.setPassword(passwordEncoder.encode(userDto.password()));
        user.setRole(userDto.role());
        var savedUser = userRepo.save(user);
        return new AuthResponseDto(" User Created",savedUser.getUsername(),"");

    }

    @PostMapping("/authenticate")
    public AuthResponseDto authenticateUser(@RequestBody AuthRequestDto credentials, HttpServletRequest request){
        log.info(credentials.toString());
        UserDetails user = userDetailsService.loadUserByUsername(credentials.username());

        if(passwordEncoder.matches(credentials.password(),user.getPassword())){

           String token = jwtUtil.generateTokenFromUsername(user.getUsername());

            return new AuthResponseDto("Authenticated",user.getUsername(),token);
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid Credentials");

    }

}
