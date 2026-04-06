package com.PFGym.gym.Service;

import com.PFGym.gym.dto.ConfirmacionCuentaResponse;

public interface ConfirmacionCuentaService {

    ConfirmacionCuentaResponse confirmarCuenta(String token);
}