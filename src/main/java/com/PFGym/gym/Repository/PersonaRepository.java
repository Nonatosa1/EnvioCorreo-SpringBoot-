package com.PFGym.gym.Repository;

import com.PFGym.gym.Model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    boolean existsByCorreo(String correo);
}