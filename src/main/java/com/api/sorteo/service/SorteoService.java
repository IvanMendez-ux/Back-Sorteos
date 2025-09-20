package com.api.sorteo.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.api.sorteo.beans.*;

public interface SorteoService {
	List<Clientes> getClientes(Integer sorteoId);

	List<Sorteos> getSorteos();

	Clientes realizarSorteo(Integer sorteoId);

	Sorteos getSorteoById(Integer sorteoId);

	Usuarios getAuthentication(LoginRequest request);
	
	Boolean getRegister(RegisterRequest request);

	List<Premios> getPremios();
	
	Premios getPremioById(Integer premioId);
	
	List<Tickets> getTicketsStatus(Integer sorteoId);

	Boolean getInsertPremio(String nombre, String descripcion, String precioTicket, String totalTicket, Date fechaSorteo,
			MultipartFile imagen);
	
	List<Ventas> getVentas(Integer premioId);
	
	 Map<String, Object> postIniciarTransaccion(Paso1 request);
	
}
