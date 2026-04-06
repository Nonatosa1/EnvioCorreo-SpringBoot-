package com.PFGym.gym.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroUsuarioPersistido {

    private Long miembroId;
    private Long usuarioId;
    private String correo;
    private String nombreCompleto;
    private String token;
}