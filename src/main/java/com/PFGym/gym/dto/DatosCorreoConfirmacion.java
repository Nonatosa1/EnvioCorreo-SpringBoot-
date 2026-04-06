package com.PFGym.gym.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatosCorreoConfirmacion {

    private String destinatario;
    private String nombreCompleto;
    private String token;
}
