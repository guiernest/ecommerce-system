package br.com.ecommercesystem.service.usuario;

import br.com.ecommercesystem.config.security.JwtTokenService;
import br.com.ecommercesystem.domain.UsuarioPrincipal;
import br.com.ecommercesystem.dto.UsuarioLoginDTO;
import br.com.ecommercesystem.dto.UsuarioRegisterDTO;
import br.com.ecommercesystem.enums.ERole;
import br.com.ecommercesystem.persistence.entity.Usuario;
import br.com.ecommercesystem.persistence.repository.jpa.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;

    public void register(UsuarioRegisterDTO dto) {
        if (usuarioRepository.findByUsername(dto.getUserName()).isPresent()) {
            throw new RuntimeException("Email já cadastrado");
        }

        Usuario user = Usuario.builder()
                .nome(dto.getNome())
                .username(dto.getUserName())
                .password(passwordEncoder.encode(dto.getSenha()))
                .role(ERole.USER)
                .build();

        usuarioRepository.save(user);
    }

    public String login(UsuarioLoginDTO dto) {
        var authToken = new UsernamePasswordAuthenticationToken(dto.getUserName(), dto.getSenha());
        authenticationManager.authenticate(authToken);

        var user = usuarioRepository.findByUsername(dto.getUserName())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        return jwtTokenService.generateToken(new UsuarioPrincipal(user));
    }
}