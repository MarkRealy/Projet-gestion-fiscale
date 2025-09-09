package com.dgi.gestionfiscale.service.security;

import com.dgi.gestionfiscale.model.User;
import com.dgi.gestionfiscale.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        return userRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> { // Si non trouvé par username, tenter par email
                    log.debug("Utilisateur non trouvé par username: {}. Tentative de recherche par email.", identifier);
                    return userRepository.findByEmailIgnoreCase(identifier);
                })
                .orElseThrow(() -> {
                    log.warn("Utilisateur non trouvé avec l'identifiant (username ou email) : {}", identifier);
                    return new UsernameNotFoundException("Utilisateur non trouvé avec l'identifiant : " + identifier);
                });
    }
}