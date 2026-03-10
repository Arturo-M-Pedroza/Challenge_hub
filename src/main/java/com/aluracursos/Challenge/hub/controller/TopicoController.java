package com.aluracursos.Challenge.hub.controller;

import com.aluracursos.Challenge.hub.domain.topico.*;
import com.aluracursos.Challenge.hub.domain.usuario.Usuario;
import com.aluracursos.Challenge.hub.domain.usuario.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @PostMapping
    public void registrar(@RequestBody @Valid DatosRegistroTopico datos){

        if(topicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())){
            throw new RuntimeException("Tópico duplicado");
        }

        Usuario autor = usuarioRepository.getReferenceById(datos.usuarioId());

        Topico topico = new Topico(datos, autor);

        topicoRepository.save(topico);
    }

    @GetMapping
    public ResponseEntity<Page<DatosListadoTopico>> listadoTopicos(@PageableDefault(size = 2) Pageable paginacion) {
        return ResponseEntity.ok(topicoRepository.findAll(paginacion).map(DatosListadoTopico::new));
    }

    @GetMapping("/{id}")
    public DatosDetalleTopico detallar(@PathVariable Long id){

        Topico topico = topicoRepository.getReferenceById(id);

        return new DatosDetalleTopico(topico);
    }

    @PutMapping("/{id}")
    public void actualizar(@PathVariable Long id,
                           @RequestBody @Valid DatosActualizarTopico datos){

        var topicoOptional = topicoRepository.findById(id);

        if(topicoOptional.isPresent()){

            if(topicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())){
                throw new RuntimeException("Ya existe un tópico con el mismo título y mensaje");
            }

            Topico topico = topicoOptional.get();

            topico.actualizarDatos(datos);

            topicoRepository.save(topico);

        } else {
            throw new RuntimeException("Tópico no encontrado");
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity eliminar(@PathVariable Long id){

        var topico = topicoRepository.findById(id);

        if(topico.isPresent()){
            topicoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
