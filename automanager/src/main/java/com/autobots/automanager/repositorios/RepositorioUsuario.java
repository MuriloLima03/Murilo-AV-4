package com.autobots.automanager.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.CredencialUsuarioSenha;

@Repository
public interface RepositorioUsuario extends JpaRepository<Usuario, Long> {

	Usuario findByNome(String nome);

	@Query("""
        SELECT u
        FROM Usuario u
        JOIN u.credencial c
        WHERE TREAT(c AS CredencialUsuarioSenha).nomeUsuario = :nomeUsuario
    """)
	Usuario findByCredencialNomeUsuario(@Param("nomeUsuario") String nomeUsuario);
}