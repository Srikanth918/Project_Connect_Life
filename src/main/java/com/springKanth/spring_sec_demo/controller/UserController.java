package com.springKanth.spring_sec_demo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.springKanth.spring_sec_demo.model.RegistrationRequest;
import com.springKanth.spring_sec_demo.model.User;
//import com.springKanth.spring_sec_demo.service.JwtService;
import com.springKanth.spring_sec_demo.service.JwtService;
import com.springKanth.spring_sec_demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class UserController {

    @Autowired
    private UserService service;

    @Autowired
    private JwtService jwtService;

    @Autowired
    AuthenticationManager authenticationManager;

//    @PostMapping("register")
//    public User register(@RequestBody User user) {
//        System.out.println("sending the user details to mydb-DB");
//        return service.savUser(user);
//    }

    @PostMapping("register")
    public ResponseEntity<?> register(@RequestBody User user) {
        System.out.println("Sending user details to mydb-DB");

        // Optional: Add simple validation here or delegate to service
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return ResponseEntity.badRequest().body("Username is required");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().body("Password is required");
        }
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().body("Email is required");
        }

        // Check uniqueness here or inside service method
        if (service.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Username is already taken");
        }
        if (service.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email is already registered");
        }

        User savedUser = service.savUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }





    //The below is to get the token from the server when we have loged in
//    @PostMapping("login")
//    public String login(@RequestBody User user) {
//        Authentication authentication = authenticationManager
//                .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
//        if (authentication.isAuthenticated()) {
////            return "success";
////            System.out.println("we are getting the token");
//            return jwtService.generateToken(user.getUsername());
//        } else {
//
//            return "login failed";
//        }
//    }
    @PostMapping("login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
            );

            if (authentication.isAuthenticated()) {
                String token = jwtService.generateToken(user.getUsername());

                // Return JSON response with token
                return ResponseEntity.ok().body(
                        new java.util.HashMap<String, String>() {{
                            put("token", token);
                            put("message", "Login successful");
                        }}
                );
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        new java.util.HashMap<String, String>() {{
                            put("error", "Invalid username or password");
                        }}
                );
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new java.util.HashMap<String, String>() {{
                        put("error", "Login failed: " + e.getMessage());
                    }}
            );
        }
    }


    @PostMapping("/llm-api")
    public String llmApi(@RequestBody String input) {
        try {
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Forward the exact JSON received from Postman
            HttpEntity<String> entity = new HttpEntity<>(input, headers);

            // Call external API
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://santosh-ai-path-api.onrender.com/path-recommendations";

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            //
            ObjectMapper mapper = new ObjectMapper();
            JsonNode responseJson = mapper.readTree(response.getBody());

            return responseJson.get("recommendation").asText();

        }
        catch (Exception e) {
            return "Error occurred: " + e.getMessage();
        }
    }

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> data) {
        String email = data.get("email");
        String mobile = data.get("mobileNumber");
        // Generate & send OTP
        boolean sent = service.sendOtp(email, mobile);
        if (sent) return ResponseEntity.ok("OTP sent");
        else return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP");
    }

    @PostMapping("/verify-otp-register")
    public ResponseEntity<?> verifyOtpRegister(@RequestBody RegistrationRequest req) {
        boolean validOtp = service.verifyOtp(req.getEmail(), req.getOtp());
        if (!validOtp) {
            return ResponseEntity.badRequest().body("Invalid OTP");
        }
        User user = req.toUser();
        service.savUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered");
    }

}
