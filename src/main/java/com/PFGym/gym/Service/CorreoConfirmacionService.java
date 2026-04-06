package com.PFGym.gym.Service;

import com.PFGym.gym.dto.DatosCorreoConfirmacion;

public interface CorreoConfirmacionService {

    void enviarCorreoConfirmacion(DatosCorreoConfirmacion datos);
}