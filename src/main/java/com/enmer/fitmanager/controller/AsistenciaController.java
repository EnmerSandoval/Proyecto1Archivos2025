/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.controller;

import com.enmer.fitmanager.model.Asistencia;
import com.enmer.fitmanager.service.AsistenciaService;
import java.time.OffsetDateTime;
import java.util.List;

/**
 *
 * @author Admin
 */
public class AsistenciaController {
    private final AsistenciaService service;
    
    public AsistenciaController(AsistenciaService as){
        this.service = as;
    }
    
    public void registrar(Asistencia asistencia) throws Exception{
        service.registrar(asistencia);
    }
    
    public List<Asistencia> listaAsistencia(Long idCliente, OffsetDateTime desde, OffsetDateTime hasta, int limit, int offset) throws Exception{
        return service.historial(idCliente, desde, hasta, limit, offset);
    }
}
