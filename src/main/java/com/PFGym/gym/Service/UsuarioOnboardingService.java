package com.PFGym.gym.Service;

import com.PFGym.gym.dto.UsuarioRegistroRequest;
import com.PFGym.gym.dto.UsuarioRegistroResponse;

public interface UsuarioOnboardingService {

    UsuarioRegistroResponse registrarYEnviarConfirmacion(UsuarioRegistroRequest request);
}
