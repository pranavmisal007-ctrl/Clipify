package com.clipify.security;

import com.clipify.CustomExceptions.SubdomainExistsException;
import com.clipify.CustomExceptions.UserNameExsitsException;
import com.clipify.dto.LoginRequestDto;
import com.clipify.dto.NewUserSignupForm;
import com.clipify.dto.SignupRequestDto;
import com.clipify.dto.SignupResponseDto;
import com.clipify.model.AuthProviderTypes;
import com.clipify.model.Pro;
import com.clipify.model.Roles;
import com.clipify.model.User;
import com.clipify.repo.ProRepository;
import com.clipify.repo.UserRepository;
import com.clipify.service.UserDetailsImpl;
import com.clipify.util.JwtUtils;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProRepository proRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Transactional
    public User signupInternal(SignupRequestDto signupRequestDto, AuthProviderTypes authProviderTypes, String providerId) {
        if (userRepository.existsByUsername(signupRequestDto.getUsername())) {
            throw new BadCredentialsException("User already exist");
        }
        if (userRepository.existsByEmail(signupRequestDto.getEmail())) {
            throw new BadCredentialsException("Email already exists");
        }
        String subDomain = signupRequestDto.getSubDomain();
        if (subDomain != null && !subDomain.isBlank()) {
            if (proRepository.existsBySubdomainName(subDomain)) {
                throw new BadCredentialsException("Subdomain already taken");
            }
        }

        User user = new User();
        user.setUsername(signupRequestDto.getUsername());
        user.setEmail(signupRequestDto.getEmail());
        user.setProviderTypes(authProviderTypes);
        user.setProviderId(providerId);
        user.setRoles(Set.of(Roles.PRO));

        if (authProviderTypes == AuthProviderTypes.EMAIL) {
            user.setPassword(passwordEncoder.encode(signupRequestDto.getPassword()));
        }

        userRepository.save(user);

        if (user.getRoles().contains(Roles.PRO) && subDomain != null && !subDomain.isBlank()) {
            Pro pro = new Pro();
            pro.setSubdomainName(subDomain);
            pro.setUser(user);
            proRepository.save(pro);
            user.setPro(pro);
        }

        return user;
    }

    public SignupResponseDto signup(SignupRequestDto signupRequestDto) {
        User user = signupInternal(signupRequestDto, AuthProviderTypes.EMAIL, null);
        return new SignupResponseDto(user.getId(), user.getUsername());
    }

    public String login(LoginRequestDto loginRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return jwtUtils.generateToken(userDetails);
    }

    @Transactional
    public int onboard(NewUserSignupForm newUserSignupForm, User user) {
        User dbUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!dbUser.getUsername().equals(newUserSignupForm.getUserName()) &&
                userRepository.existsByUsername(newUserSignupForm.getUserName())) {
            throw new UserNameExsitsException("User with this Username exists use any other username.");
        }
        dbUser.setUsername(newUserSignupForm.getUserName());

        if (proRepository.existsBySubdomainName(newUserSignupForm.getSubdomain())) {
            throw new SubdomainExistsException("User with this Subdomain exists use any other subdomain.");
        }

        Pro pro = dbUser.getPro();
        if (pro == null) {
            pro = new Pro();
            pro.setUser(dbUser);
            dbUser.setPro(pro);
        }
        pro.setSubdomainName(newUserSignupForm.getSubdomain());

        userRepository.save(dbUser);
        return 1;
    }
}
