package com.PFGym.gym.Service.Impl;

import com.PFGym.gym.dto.ConfirmacionCuentaResponse;
import com.PFGym.gym.Model.Usuario;
import com.PFGym.gym.Model.TokenRecuperacion;
import com.PFGym.gym.Exception.ValidationException;
import com.PFGym.gym.Repository.UsuarioRepository;
import com.PFGym.gym.Repository.TokenRecuperacionRepository;
import com.PFGym.gym.Service.ConfirmacionCuentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConfirmacionCuentaServiceImpl implements ConfirmacionCuentaService {

    private final TokenRecuperacionRepository tokenRecuperacionRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public ConfirmacionCuentaResponse confirmarCuenta(String token) {

        if (!StringUtils.hasText(token)) {
            throw new ValidationException("El token de confirmación es obligatorio.");
        }

        TokenRecuperacion tokenEntidad = tokenRecuperacionRepository.findByToken(token)
                .orElseThrow(() -> new ValidationException("El token de confirmación no es válido."));

        if (Boolean.TRUE.equals(tokenEntidad.getUsado())) {
            throw new ValidationException("El token ya fue utilizado.");
        }

        if (tokenEntidad.getFechaExpiracion() == null ||
                tokenEntidad.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            throw new ValidationException("El token ha expirado.");
        }

        Usuario usuario = tokenEntidad.getUsuario();
        usuario.setEstatus(true);

        tokenEntidad.setUsado(true);

        usuarioRepository.save(usuario);
        tokenRecuperacionRepository.save(tokenEntidad);

        return ConfirmacionCuentaResponse.builder()
                .usuarioId(usuario.getId())
                .correo(usuario.getUsername())
                .cuentaConfirmada(true)
                .mensaje("La cuenta fue confirmada correctamente.")
                .build();
    }
}