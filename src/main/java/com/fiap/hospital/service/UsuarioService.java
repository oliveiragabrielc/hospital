package com.fiap.hospital.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.fiap.hospital.configuration.CustomUserDetails;
import com.fiap.hospital.model.Usuario;
import com.fiap.hospital.repository.UsuarioRepository;

@Service
public class UsuarioService implements UserDetailsService {

    private UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByNome(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));
                System.out.println(usuario.getSenha());
                System.out.println("Pra ver se é a mesma coisa: " + new BCryptPasswordEncoder().encode("123456"));

        return new CustomUserDetails(usuario);
    }

}
