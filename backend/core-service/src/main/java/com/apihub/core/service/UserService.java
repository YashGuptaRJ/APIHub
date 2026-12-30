package com.apihub.core.service;
import com.apihub.core.exception.UserNotFoundException;
import com.apihub.core.dto.UserProfileResponse;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.apihub.core.entity.User;
import com.apihub.core.dto.LoginRequest;
import com.apihub.core.dto.RegisterRequest;
import com.apihub.core.repository.UserRepository;
import com.apihub.core.dto.ProviderRegisterRequest;
@Service
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository,JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }
    
    //use this for testing purpose

    public User registerUser(RegisterRequest request) {

    	/*
    	 * existsByEmail() database mein email check karega.
           Agar email already present hai, registration stop ho jayega.
           Agar email new hai, user save ho jayega.*
           */
    	
    	if(userRepository.existsByEmail(request.getEmail())) {
    		throw new RuntimeException("Email Already Registered");}
    	//Abhi duplicate email hone par RuntimeException throw ho raha hai
    	
    	
    	/*
    	 * RegisterRequest se user details receive hongi.
           Password BCrypt se hash hoga.
           userRepository.save() database mein user save karega*/
    	
        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        return userRepository.save(user);
    }
    
    public String loginUser(LoginRequest request) {
    	//step1  email se user find karo
    	User user = userRepository.findByEmail(request.getEmail())
    			.orElseThrow(()-> new RuntimeException("User Not found"));
    	
    	//Password verify karo
    	if(!passwordEncoder.matches(request.getPassword(),user.getPassword())) {
    		throw new RuntimeException("Invalid Password");
    	}
    	
    	// Step 3: JWT token generate karo
        String token = jwtService.generateToken(user.getEmail());

        return token;
    }
    
    public User registerProvider(ProviderRegisterRequest request) {

        // Step 1: Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email Already Registered");
        }

        // Step 2: Create new user
        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        // Step 3: Encrypt password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Step 4: Assign provider role
        user.setRole("API_PROVIDER");

        // Step 5: Save provider in database
        return userRepository.save(user);
    }
    
    public UserProfileResponse getCurrentUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UserNotFoundException("User not found with email: " + email));

        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
    
   
}