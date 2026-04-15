package com.cafeteria.attendance.service;

import com.cafeteria.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security llama a este servicio durante la autenticación.
 *
 * El flujo es:
 *   1. AuthController recibe username + password
 *   2. Spring Security llama a loadUserByUsername(username)
 *   3. Nosotros buscamos en la BD y devolvemos el User
 *   4. Spring compara la password ingresada con el hash almacenado
 *   5. Si todo ok → generamos el JWT
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                    new UsernameNotFoundException("Usuario no encontrado: " + username)
                );
    }
}
