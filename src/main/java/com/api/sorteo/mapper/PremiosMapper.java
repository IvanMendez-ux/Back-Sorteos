package com.api.sorteo.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.api.sorteo.beans.Premios;

public class PremiosMapper implements RowMapper<Premios> {

	@Override
	public Premios mapRow(ResultSet rs, int i) throws SQLException {
		Premios premios = new Premios();
		premios.setNombre(rs.getString("nombre"));
		premios.setId(rs.getInt("id"));
		premios.setDescripcion(rs.getString("descripcion"));
		premios.setImagen(rs.getString("imagen"));
		premios.setPrecio(rs.getString("precio_ticket"));
		premios.setEstado(rs.getInt("estado"));
		premios.setCantTickets(rs.getInt("total_tickets"));
		premios.setFechaSorteo(rs.getTimestamp("fecha_sorteo"));
		
		return premios;
	}
}