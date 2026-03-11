package com.aluracursos.Challenge.hub.controller;

import com.aluracursos.Challenge.hub.domain.usuario.DatosAutenticacionUsuario;
import com.aluracursos.Challenge.hub.domain.usuario.Usuario;
import com.aluracursos.Challenge.hub.infra.security.AutenticacionService;
import com.aluracursos.Challenge.hub.infra.security.DatosJWTToken;
import com.aluracursos.Challenge.hub.infra.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class AutenticacionController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private AutenticacionService autenticacionService;

    @PostMapping
    public ResponseEntity autenticarUsuario(@RequestBody @Valid DatosAutenticacionUsuario datosAutenticacionUsuario) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        var userDetails = autenticacionService.loadUserByUsername(datosAutenticacionUsuario.login());
        System.out.println("=== CLAVE EN BD: " + userDetails.getPassword());
        System.out.println("=== CLAVE RECIBIDA: " + datosAutenticacionUsuario.clave());
        System.out.println("=== COINCIDEN: " + encoder.matches(datosAutenticacionUsuario.clave(), userDetails.getPassword()));

        try {
            Authentication authToken = new UsernamePasswordAuthenticationToken(
                    datosAutenticacionUsuario.login(),
                    datosAutenticacionUsuario.clave());
            System.out.println("=== ANTES DE AUTHENTICATE ===");
            var usuarioAutenticado = authenticationManager.authenticate(authToken);
            System.out.println("=== AUTENTICACION EXITOSA ===");
            var JWTtoken = tokenService.generarToken((Usuario) usuarioAutenticado.getPrincipal());
            return ResponseEntity.ok(new DatosJWTToken(JWTtoken));
        } catch (Exception e) {
            System.out.println("=== ERROR: " + e.getClass().getName() + " ===");
            System.out.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

}
