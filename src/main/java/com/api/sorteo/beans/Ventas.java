package com.api.sorteo.beans;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Ventas {
	Integer premioId;
	String premio;
	String comprador;
	String estado;
	Date fechaCompra;
	Integer monto;
	Integer ticket;
}
