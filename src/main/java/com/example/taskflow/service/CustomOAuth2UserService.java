package com.example.taskflow.service;

import com.example.taskflow.model.User;
import com.example.taskflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();
        String providerId = oAuth2User.getAttribute("sub");
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        User user = userRepository.findByProviderAndProviderId(provider, providerId).orElse(null);

        if (user == null) {
            user = userRepository.findByEmail(email).orElse(null);

            if (user == null) {
                user = new User();
                user.setUsername(email != null ? email.split("@")[0] : "google_" + providerId);
                user.setEmail(email);
                user.setPassword("");
                user.setFullName(name);
                user.setProvider(provider);
                user.setProviderId(providerId);
                user.setAvatarUrl(oAuth2User.getAttribute("picture"));
            } else {
                user.setProvider(provider);
                user.setProviderId(providerId);
                if (user.getAvatarUrl() == null) {
                    user.setAvatarUrl(oAuth2User.getAttribute("picture"));
                }
            }

            userRepository.save(user);
        }

        Map<String, Object> attributes = oAuth2User.getAttributes();
        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "email"
        );
    }
}
