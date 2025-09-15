package com.api.sorteo.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.api.sorteo.beans.Usuarios;
import com.api.sorteo.beans.Ventas;

public class VentasMapper implements RowMapper<Ventas>{
	@Override
	public Ventas mapRow(ResultSet rs, int rowNum) throws SQLException {
		Ventas u = new Ventas();
		u.setPremio(rs.getString("nombre"));
		u.setEstado(rs.getString("estado"));
		u.setComprador(rs.getString("comprador"));
		u.setFechaCompra(rs.getDate("fecha_compra"));
		u.setMonto(rs.getInt("monto"));
		u.setTicket(rs.getInt("ticket"));
		u.setPremioId(rs.getInt("id_premio"));
		
		return u;
	}
}
