package tech.mk.securityApi.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.mk.securityApi.configuration.JwtUtils;
import tech.mk.securityApi.entity.Users;
import tech.mk.securityApi.repository.UsersRepository;
import tech.mk.securityApi.services.CustumUsersDetailService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final CustumUsersDetailService custumUsersDetailService;
    private final AuthenticationManager authenticationManager;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Users user){

        if(usersRepository.findByUsername(user.getUsername() ) != null){
            return ResponseEntity.badRequest().body("Username is already taken");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(  usersRepository.save(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Users user){
        try{
            Authentication authentication = authenticationManager.authenticate(new
                    UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
            if(authentication.isAuthenticated()){
                Map<String,Object> authdata = new HashMap<>();
                authdata.put("token",jwtUtils.generateToken(user.getUsername()));
                authdata.put("type","Bearer");
                return ResponseEntity.ok(authdata);
            }
            return ResponseEntity.status(401).body("Invalid Credentials");
        }catch (AuthenticationException e){
            log.error(e.getMessage());
            return ResponseEntity.status(401).body("Invalid Credentials");
        }
    }

}
