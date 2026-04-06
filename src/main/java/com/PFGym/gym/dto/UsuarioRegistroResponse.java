package com.PFGym.gym.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioRegistroResponse {

    private Long miembroId;
    private Long usuarioId;
    private String correo;
    private Boolean correoEnviado;
    private String mensaje;
}
