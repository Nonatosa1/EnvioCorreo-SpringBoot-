package com.PFGym.gym.Service.Impl;

import com.PFGym.gym.dto.*;
import com.PFGym.gym.Exception.EmailDispatchException;
import com.PFGym.gym.Service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioOnboardingServiceImpl implements UsuarioOnboardingService {

    private final RegistroUsuarioService registroUsuarioService;
    private final CorreoConfirmacionService correoConfirmacionService;

    @Override
    public UsuarioRegistroResponse registrarYEnviarConfirmacion(UsuarioRegistroRequest request) {

        RegistroUsuarioPersistido registro = registroUsuarioService.registrarUsuarioPendiente(request);

        try {
            correoConfirmacionService.enviarCorreoConfirmacion(
                    DatosCorreoConfirmacion.builder()
                            .destinatario(registro.getCorreo())
                            .nombreCompleto(registro.getNombreCompleto())
                            .token(registro.getToken())
                            .build()
            );

            return UsuarioRegistroResponse.builder()
                    .miembroId(registro.getMiembroId())
                    .usuarioId(registro.getUsuarioId())
                    .correo(registro.getCorreo())
                    .correoEnviado(true)
                    .mensaje("Usuario registrado correctamente. Se envió el correo de confirmación.")
                    .build();

        } catch (EmailDispatchException ex) {
            log.error("El usuario se registró correctamente, pero falló el envío de correo. usuarioId={}",
                    registro.getUsuarioId(), ex);

            return UsuarioRegistroResponse.builder()
                    .miembroId(registro.getMiembroId())
                    .usuarioId(registro.getUsuarioId())
                    .correo(registro.getCorreo())
                    .correoEnviado(false)
                    .mensaje("Usuario registrado correctamente, pero no se pudo enviar el correo de confirmación.")
                    .build();
        }
    }
}