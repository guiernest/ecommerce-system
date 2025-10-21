package br.com.ecommercesystem.controller.impl;


import br.com.ecommercesystem.dto.UsuarioLoginDTO;
import br.com.ecommercesystem.dto.UsuarioRegisterDTO;
import br.com.ecommercesystem.service.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody UsuarioRegisterDTO dto) {
        usuarioService.register(dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UsuarioLoginDTO dto) {
        String token = usuarioService.login(dto);
        return ResponseEntity.ok(token);
    }
}