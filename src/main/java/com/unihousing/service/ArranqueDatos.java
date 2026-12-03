package com.unihousing.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Tareas de consistencia al arrancar: todas las cuentas deben estar verificadas. */
@Component
public class ArranqueDatos implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(ArranqueDatos.class);
    private final UsuarioService usuarios;

    public ArranqueDatos(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public void run(ApplicationArguments args) {
        int n = usuarios.verificarTodos();
        if (n > 0) log.info("Se verificaron {} cuenta(s) que estaban sin verificar.", n);
    }
}
