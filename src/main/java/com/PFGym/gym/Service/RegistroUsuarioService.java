package com.PFGym.gym.Service;

import com.PFGym.gym.dto.RegistroUsuarioPersistido;
import com.PFGym.gym.dto.UsuarioRegistroRequest;

public interface RegistroUsuarioService {

    RegistroUsuarioPersistido registrarUsuarioPendiente(UsuarioRegistroRequest request);
}
