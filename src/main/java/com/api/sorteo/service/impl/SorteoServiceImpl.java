package com.api.sorteo.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import com.api.sorteo.beans.Clientes;
import com.api.sorteo.beans.InvalidLoginException;
import com.api.sorteo.beans.Sorteos;
import com.api.sorteo.beans.Tickets;
import com.api.sorteo.beans.Usuarios;
import com.api.sorteo.beans.Ventas;
import com.api.sorteo.beans.LoginRequest;
import com.api.sorteo.beans.Paso1;
import com.api.sorteo.beans.Premios;
import com.api.sorteo.beans.RegisterRequest;
import com.api.sorteo.dao.SorteoDAO;
import com.api.sorteo.service.SorteoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Service
public class SorteoServiceImpl implements SorteoService {
	@Value("${pagopar.token.publico}")
	private String comercioTokenPublico;

	@Value("${pagopar.token.privado}")
	private String comercioTokenPrivado;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	SorteoDAO sorteoDao;

	BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Override
	public List<Clientes> getClientes(Integer sorteoId) {
		List<Clientes> clientes = new ArrayList<>();
		clientes = sorteoDao.getClientes(sorteoId);
		return clientes;
	}

	@Override
	public List<Sorteos> getSorteos() {
		List<Sorteos> sorteos = new ArrayList<>();
		sorteos = sorteoDao.getSorteos();
		return sorteos;
	}

	@Override
	public List<Premios> getPremios() {
		List<Premios> premios = new ArrayList<>();
		premios = sorteoDao.getPremios();

		return premios;
	}

	@Override
	public Sorteos getSorteoById(Integer sorteoId) {
		Sorteos sorteos = new Sorteos();
		sorteos = sorteoDao.getSorteoById(sorteoId);
		return sorteos;
	}

	@Override
	public Clientes realizarSorteo(Integer idSorteo) {
		List<Clientes> participantes = sorteoDao.getClientes(idSorteo);

		Sorteos sorteo = sorteoDao.getSorteoById(idSorteo);

		if (participantes.isEmpty()) {
			throw new RuntimeException("No hay participantes en el sorteo " + idSorteo);
		}

		List<Clientes> candidatos = participantes.stream().filter(
				c -> sorteo.getGenero().equalsIgnoreCase("U") || sorteo.getGenero().equalsIgnoreCase(c.getSexo()))
				.toList();

		Random random = new Random();
		int indexGanador = random.nextInt(candidatos.size());

		return participantes.get(indexGanador);
	}

	@Override
	public Usuarios getAuthentication(LoginRequest request) {
		Usuarios usuario = new Usuarios();
		usuario = sorteoDao.getLogin(request.getUsername(), request.getPassword());

		if (usuario == null) {
			throw new InvalidLoginException(400, "Usuario no encontrado");
		}

		if (!encoder.matches(request.getPassword(), usuario.getPassword())) {
			throw new InvalidLoginException(401, "Contraseña incorrecta");
		}
		return usuario;
	}

	@Override
	public Boolean getRegister(RegisterRequest request) {
		Boolean register = sorteoDao.getRegister(request);
		return register;
	}

	@Override
	public Premios getPremioById(Integer premioId) {
		Premios premio = new Premios();
		premio = sorteoDao.getPremioById(premioId);
		return premio;
	}

	@Override
	public List<Tickets> getTicketsStatus(Integer sorteoId) {
		List<Tickets> tickets = new ArrayList<>();
		tickets = sorteoDao.getTicketsStatus(sorteoId);

		return tickets;
	}

	@Override
	public Boolean getInsertPremio(String nombre, String descripcion, String precioTicket, String totalTicket,
			Date fechaSorteo, MultipartFile imagen) {
		Boolean register = sorteoDao.getRegister(nombre, descripcion, precioTicket, totalTicket, fechaSorteo, imagen);
		return register;
	}

	@Override
	public List<Ventas> getVentas(Integer premioId) {
		List<Ventas> ventas = new ArrayList<>();
		ventas = sorteoDao.getVentas(premioId);

		return ventas;
	}

	public Map<String, Object> postIniciarTransaccion(Paso1 request) {
	    try {
	        String idPedido = "PEDIDO-" + System.currentTimeMillis();
	        double montoTotal = request.getItems().stream()
	            .mapToDouble(item -> item.getPrecioUnitario() * item.getCantidadTickets())
	            .sum();
	        
	        String token = generarToken(comercioTokenPrivado, idPedido, montoTotal);
	        
	        LocalDateTime fechaLimite = LocalDateTime.now().plusHours(24);
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	        String fechaMaximaPago = fechaLimite.format(formatter);

	        Map<String, Object> jsonRequest = new HashMap<>();
	        jsonRequest.put("token", token); // 🔑 token privado
	        jsonRequest.put("public_key", comercioTokenPublico); // 🔑 token público
	        jsonRequest.put("monto_total", montoTotal);
	        jsonRequest.put("tipo_pedido", "VENTA-COMERCIO");
	        jsonRequest.put("id_pedido_comercio", idPedido);
	        jsonRequest.put("descripcion_resumen", "Compra de tickets para sorteo");
	        jsonRequest.put("comprador", obtenerDatosDelUsuario(request.getIdUsuario()));

	        List<Map<String, Object>> items = request.getItems().stream().map(item -> {
	            Map<String, Object> itemMap = new HashMap<>();
	            itemMap.put("ciudad", "1");
	            itemMap.put("nombre", "Ticket para " + item.getIdPremio());
	            itemMap.put("cantidad", item.getCantidadTickets());
	            itemMap.put("categoria", "909");
	            itemMap.put("public_key", comercioTokenPublico);
	            itemMap.put("url_imagen", "");
	            itemMap.put("descripcion", "Ticket para el sorteo del " + item.getIdPremio());
	            itemMap.put("id_producto", item.getIdPremio()); 
	            itemMap.put("precio_total", item.getPrecioUnitario() * item.getCantidadTickets());
	            itemMap.put("vendedor_telefono", "");
	            itemMap.put("vendedor_direccion", "");
	            itemMap.put("vendedor_direccion_referencia", "");
	            itemMap.put("vendedor_direccion_coordenadas", "");
	              
	            return itemMap;
	        }).toList();

	        jsonRequest.put("compras_items", items); // items → compras_items
	        
	        // opcional: fecha máxima de pago
	         jsonRequest.put("fecha_maxima_pago", fechaMaximaPago);

	        // opcional: forma de pago (9 = todas)
	        jsonRequest.put("forma_pago", 9);

	        RestTemplate restTemplate = new RestTemplate();
	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_JSON);

	        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(jsonRequest, headers);

	        ResponseEntity<Map> response = restTemplate.postForEntity(
	                "https://api.pagopar.com/api/comercios/2.0/iniciar-transaccion",
	                entity,
	                Map.class
	        );

	        return response.getBody();

	    } catch (Exception e) {
	        e.printStackTrace();
	        return null;
	    }
	}

	private String generarHashSha1(String idPedido, double montoTotal) throws Exception {
		String cadena = comercioTokenPrivado + idPedido + String.valueOf(montoTotal);
		MessageDigest digest = MessageDigest.getInstance("SHA-1");
		byte[] hashBytes = digest.digest(cadena.getBytes(StandardCharsets.UTF_8));
		StringBuilder sb = new StringBuilder();
		for (byte b : hashBytes) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}

	private Map<String, Object> obtenerDatosDelUsuario(String idUsuario) {

		Map<String, Object> datosUsuarioDb = sorteoDao.ObtenerDatosUsuarioPagopar(idUsuario);

		if (datosUsuarioDb == null) {
			return new HashMap<>();
		}

		Map<String, Object> comprador = new HashMap<>();
		comprador.put("ruc", "");
		comprador.put("email", datosUsuarioDb.get("correo"));
		comprador.put("nombre", datosUsuarioDb.get("nombre"));

		comprador.put("ciudad", "1");
		comprador.put("direccion", "");
		comprador.put("coordenadas", "");
		comprador.put("documento", datosUsuarioDb.get("ci"));
		comprador.put("telefono", datosUsuarioDb.get("telefono"));
		comprador.put("tipo_documento", "CI");
		comprador.put("razon_social", "");
	    comprador.put("direccion_referencia", "");
		return comprador;
	}
	
	private String montoToPhpString(double monto) {
	    // Simula strval(floatval(...)) de PHP
	    BigDecimal bd = BigDecimal.valueOf(monto).stripTrailingZeros();
	    return bd.toPlainString();
	}

	private String sha1Hex(String input) {
	    try {
	        MessageDigest md = MessageDigest.getInstance("SHA-1");
	        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
	        StringBuilder sb = new StringBuilder();
	        for (byte b : digest) {
	            sb.append(String.format("%02x", b));
	        }
	        return sb.toString();
	    } catch (Exception e) {
	        throw new RuntimeException("Error calculando SHA-1", e);
	    }
	}

	private String generarToken(String comercioTokenPrivado, String idPedido, double montoTotal) {
	    String montoStr = montoToPhpString(montoTotal);
	    String input = comercioTokenPrivado + idPedido + montoStr;
	    return sha1Hex(input);
	}

}
