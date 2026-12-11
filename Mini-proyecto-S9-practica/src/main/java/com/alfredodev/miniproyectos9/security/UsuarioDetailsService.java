package com.alfredodev.miniproyectos9.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.alfredodev.miniproyectos9.domain.Usuario;
import com.alfredodev.miniproyectos9.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        // TODO Paso 2: usado solo por el AuthenticationManager al hacer login (verificar
        // password); el filtro de requests posteriores no vuelve a pasar por aca.
        // Usuario usuario = usuarioRepository.findByEmail(email)
        //     .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
        // return new User(usuario.getEmail(), usuario.getPasswordHash(),
        //     java.util.List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol())));
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2: debe cargar el Usuario por email y mapear a UserDetails con ROLE_<rol>
    }
}
