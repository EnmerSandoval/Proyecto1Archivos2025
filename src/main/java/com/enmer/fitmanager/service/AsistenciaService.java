/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.service;

import com.enmer.fitmanager.model.Asistencia;
import com.enmer.fitmanager.repository.AsistenciaRepository;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

/**
 *
 * @author Admin
 */
public class AsistenciaService {
   private final AsistenciaRepository asisRepo;
   
   public AsistenciaService(AsistenciaRepository asisRepo){
       this.asisRepo = asisRepo;
   }
   
   public void registrar(Asistencia asistencia) throws SQLException{
       if(asistencia.getIdCliente() == null){
           throw new IllegalArgumentException("Cliente no seleccionado");
       }
       if(asistencia.getIdAgencia() == null){
           throw new IllegalArgumentException("Agencia no vista");
       }
       if(asistencia.getFechaHora() == null){
           asistencia.setFechaHora(OffsetDateTime.now());
       }
       asisRepo.insert(asistencia);
   }
        
   public List<Asistencia> historial(Long idCliente, OffsetDateTime desde, OffsetDateTime hasta, int limit, int offset) throws SQLException {
        if (idCliente==null) throw new IllegalArgumentException("Cliente requerido");
        if (desde==null || hasta==null) throw new IllegalArgumentException("Rango de fechas requerido");
            return asisRepo.listByCliente(idCliente, desde, hasta, limit, offset);
   }
}
