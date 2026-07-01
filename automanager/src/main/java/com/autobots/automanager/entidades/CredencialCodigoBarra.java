package com.autobots.automanager.entidades;

import javax.persistence.Column;
import javax.persistence.Entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class CredencialCodigoBarra extends Credencial {
	@Column(nullable = false, unique = true)
	private long codigo;

	@Override
	public String getNomeUsuario() {
		return String.valueOf(codigo);
	}

	@Override
	public void setNomeUsuario(String nomeUsuario) {
		try {
			this.codigo = Long.parseLong(nomeUsuario);
		} catch (Exception e) {
			// ignore invalid parse
		}
	}

	@Override
	public String getSenha() {
		return null;
	}

	@Override
	public void setSenha(String senha) {
		// not applicable for barcode credential
	}
}