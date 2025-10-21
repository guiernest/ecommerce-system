package br.com.ecommercesystem.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioLoginDTO {
    private String userName;
    private String senha;
}