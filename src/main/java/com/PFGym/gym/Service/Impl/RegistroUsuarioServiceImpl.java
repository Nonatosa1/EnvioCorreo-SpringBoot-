package com.PFGym.gym.Service.Impl;

import com.PFGym.gym.dto.*;
import com.PFGym.gym.Model.*;
import com.PFGym.gym.Exception.*;
import com.PFGym.gym.Repository.*;
import com.PFGym.gym.Service.RegistroUsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RegistroUsuarioServiceImpl implements RegistroUsuarioService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final TokenRecuperacionRepository tokenRecuperacionRepository;

    @Override
    @Transactional
    public RegistroUsuarioPersistido registrarUsuarioPendiente(UsuarioRegistroRequest request) {
        validarRequest(request);

        String correoNormalizado = normalizarCorreo(request.getCorreo());

        try {
            validarDuplicados(correoNormalizado);

            Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                    .orElseThrow(() -> new BusinessException(
                            "No existe el rol CLIENTE. Debes crear ese rol antes de registrar usuarios."
                    ));

            Persona persona = construirPersona(request, correoNormalizado);
            persona = personaRepository.save(persona);

            Usuario usuario = construirUsuario(correoNormalizado, persona, rolCliente);
            usuario = usuarioRepository.save(usuario);

            TokenRecuperacion token = construirTokenConfirmacion(usuario);
            token = tokenRecuperacionRepository.saveAndFlush(token);

            return RegistroUsuarioPersistido.builder()
                    .miembroId(persona.getId())
                    .usuarioId(usuario.getId())
                    .correo(correoNormalizado)
                    .nombreCompleto(construirNombreCompleto(persona))
                    .token(token.getToken())
                    .build();

        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(
                    "No fue posible registrar al usuario porque ya existe información duplicada en la base de datos.",
                    ex
            );
        }
    }

    private void validarRequest(UsuarioRegistroRequest request) {
        if (request == null) {
            throw new ValidationException("El cuerpo de la petición no puede llegar vacío.");
        }

        if (!StringUtils.hasText(request.getNombre())) {
            throw new ValidationException("El nombre es obligatorio.");
        }

        if (!StringUtils.hasText(request.getApellidoPaterno())) {
            throw new ValidationException("El apellido paterno es obligatorio.");
        }

        if (request.getEdad() == null) {
            throw new ValidationException("La edad es obligatoria.");
        }

        if (request.getEdad() < 1 || request.getEdad() > 120) {
            throw new ValidationException("La edad debe estar entre 1 y 120.");
        }

        if (!StringUtils.hasText(request.getTelefono())) {
            throw new ValidationException("El teléfono es obligatorio.");
        }

        if (!StringUtils.hasText(request.getCorreo())) {
            throw new ValidationException("El correo es obligatorio.");
        }

        String correoNormalizado = normalizarCorreo(request.getCorreo());

        if (!EMAIL_PATTERN.matcher(correoNormalizado).matches()) {
            throw new ValidationException("El correo no tiene un formato válido.");
        }
    }

    private void validarDuplicados(String correoNormalizado) {
        if (personaRepository.existsByCorreo(correoNormalizado)) {
            throw new DuplicateResourceException("Ya existe un miembro registrado con ese correo.");
        }

        if (usuarioRepository.existsByUsername(correoNormalizado)) {
            throw new DuplicateResourceException("Ya existe un usuario registrado con ese correo.");
        }
    }

    private Persona construirPersona(UsuarioRegistroRequest request, String correoNormalizado) {
        return Persona.builder()
                .nombre(request.getNombre().trim())
                .apellidoPaterno(request.getApellidoPaterno().trim())
                .apellidoMaterno(
                        request.getApellidoMaterno() != null ? request.getApellidoMaterno().trim() : null
                )
                .edad(request.getEdad())
                .telefono(request.getTelefono().trim())
                .correo(correoNormalizado)
                .activo(true)
                .build();
    }

    private Usuario construirUsuario(String correoNormalizado, Persona persona, Rol rolCliente) {
        Set<Rol> roles = new HashSet<>();
        roles.add(rolCliente);

        return Usuario.builder()
                .username(correoNormalizado)
                .password(generarPasswordTemporal())
                .estatus(false)
                .persona(persona)
                .roles(roles)
                .build();
    }

    private TokenRecuperacion construirTokenConfirmacion(Usuario usuario) {
        return TokenRecuperacion.builder()
                .token(UUID.randomUUID().toString())
                .fechaExpiracion(LocalDateTime.now().plusHours(24))
                .usado(false)
                .usuario(usuario)
                .build();
    }

    private String generarPasswordTemporal() {
        return "TEMP-" + UUID.randomUUID();
    }

    private String construirNombreCompleto(Persona persona) {
        StringBuilder nombreCompleto = new StringBuilder();
        nombreCompleto.append(persona.getNombre());

        if (StringUtils.hasText(persona.getApellidoPaterno())) {
            nombreCompleto.append(" ").append(persona.getApellidoPaterno());
        }

        if (StringUtils.hasText(persona.getApellidoMaterno())) {
            nombreCompleto.append(" ").append(persona.getApellidoMaterno());
        }

        return nombreCompleto.toString().trim();
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }
}
