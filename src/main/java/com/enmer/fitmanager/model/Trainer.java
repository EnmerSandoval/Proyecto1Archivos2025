    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.model;

/**
 *
 * @author Admin
 */
public class Trainer {
    private final Long idUsuario;
    private final String nombreCompleto;
    
    public Trainer(Long idUsuario, String nombreCompleto){
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    @Override
    public String toString() {
        return nombreCompleto;
    }
    
    
    
}
