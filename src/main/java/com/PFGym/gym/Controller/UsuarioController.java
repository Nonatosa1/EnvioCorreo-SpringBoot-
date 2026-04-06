package com.PFGym.gym.Controller;

import com.PFGym.gym.dto.ConfirmacionCuentaResponse;
import com.PFGym.gym.dto.UsuarioRegistroRequest;
import com.PFGym.gym.dto.UsuarioRegistroResponse;
import com.PFGym.gym.Service.ConfirmacionCuentaService;
import com.PFGym.gym.Service.UsuarioOnboardingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioOnboardingService usuarioOnboardingService;
    private final ConfirmacionCuentaService confirmacionCuentaService;

    @Operation(
            summary = "Registrar usuario",
            description = "Registra un miembro, crea su usuario inactivo y envía el correo de confirmación."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Correo ya registrado", content = @Content)
    })
    @PostMapping("/registro")
    public ResponseEntity<UsuarioRegistroResponse> registrarUsuario(
            @RequestBody UsuarioRegistroRequest request) {

        UsuarioRegistroResponse response =
                usuarioOnboardingService.registrarYEnviarConfirmacion(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/confirmar")
    public ResponseEntity<ConfirmacionCuentaResponse> confirmarCuenta(
            @RequestParam("token") String token) {

        ConfirmacionCuentaResponse response =
                confirmacionCuentaService.confirmarCuenta(token);

        return ResponseEntity.ok(response);
    }
}