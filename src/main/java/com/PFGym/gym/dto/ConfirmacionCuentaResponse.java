package com.PFGym.gym.dto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfirmacionCuentaResponse {

    private Long usuarioId;
    private String correo;
    private Boolean cuentaConfirmada;
    private String mensaje;
}
