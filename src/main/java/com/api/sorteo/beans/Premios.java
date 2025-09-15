package com.api.sorteo.beans;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Premios {
 Integer id;
 String nombre;
 String descripcion;
 String precio;
 String imagen;
 Integer estado;
 Integer cantTickets;
 Timestamp fechaSorteo;
}
