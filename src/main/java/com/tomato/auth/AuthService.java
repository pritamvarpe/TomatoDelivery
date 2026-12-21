package com.tomato.auth;

import com.tomato.common.exception.ConflictException;
import com.tomato.common.exception.UnauthorizedException;
import com.tomato.customer.Customer;
import com.tomato.customer.CustomerRepository;
import com.tomato.restaurant.Restaurant;
import com.tomato.restaurant.RestaurantRepository;
import com.tomato.rider.Rider;
import com.tomato.rider.RiderRepository;
import com.tomato.user.Role;
import com.tomato.user.User;
import com.tomato.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RiderRepository riderRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       CustomerRepository customerRepository,
                       RestaurantRepository restaurantRepository,
                       RiderRepository riderRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.riderRepository = riderRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered");
        }

        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                request.role()
        );
        userRepository.save(user);

        // Create role-specific profile
        if (request.role() == Role.CUSTOMER) {
            customerRepository.save(new Customer(user));
        } else if (request.role() == Role.RESTAURANT) {
            // Restaurant details can be updated later via a dedicated endpoint
            restaurantRepository.save(new Restaurant(user, request.name(), 0.0, 0.0));
        } else if (request.role() == Role.RIDER) {
            riderRepository.save(new Rider(user, 2));
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return toAuthResponse(token, user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return toAuthResponse(token, user);
    }

    public AuthResponse.UserResponse me(User user) {
        return new AuthResponse.UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    private AuthResponse toAuthResponse(String token, User user) {
        return new AuthResponse(token,
                new AuthResponse.UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }
}
