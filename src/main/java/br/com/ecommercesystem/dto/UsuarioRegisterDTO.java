package br.com.ecommercesystem.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioRegisterDTO {
    private String nome;
    private String userName;
    private String senha;
}