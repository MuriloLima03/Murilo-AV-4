package com.autobots.automanager.controles;

import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.modelos.Perfil;
import com.autobots.automanager.repositorios.RepositorioUsuario;
import com.autobots.automanager.jwt.ProvedorJwt;

@RestController
@RequestMapping("/autenticacao")
public class AutenticacaoControle {
	
	@Autowired
	private RepositorioUsuario repositorioUsuario;

	@Autowired
	private ProvedorJwt provedorJwt;
	

	
	@PostMapping("/registrar-credencial")
	public ResponseEntity<?> UregistrarCredencial(@RequestBody CredencialUsuarioSenha credencialDto) {
		try {
			// Validações
			if (credencialDto.getNomeUsuario() == null || credencialDto.getNomeUsuario().isEmpty()) {
				return ResponseEntity.badRequest().body("Nome de usuário é obrigatório");
			}
			if (credencialDto.getSenha() == null || credencialDto.getSenha().isEmpty()) {
				return ResponseEntity.badRequest().body("Senha é obrigatória");
			}
			if (repositorioUsuario.findByCredencialNomeUsuario(credencialDto.getNomeUsuario()) != null) {
				return ResponseEntity.status(HttpStatus.CONFLICT).body("Nome de usuário já existe");
			}
			
			BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();
			CredencialUsuarioSenha credencial = new CredencialUsuarioSenha();
			credencial.setNomeUsuario(credencialDto.getNomeUsuario());
			credencial.setSenha(codificador.encode(credencialDto.getSenha()));
			credencial.setCriacao(new Date());
			credencial.setInativo(false);

			Usuario usuario = new Usuario();
			usuario.setNome(credencialDto.getNomeUsuario());
			usuario.setCredencial(credencial);
			usuario.getPerfis().add(Perfil.ROLE_CLIENTE);

			repositorioUsuario.save(usuario);
			
			return ResponseEntity.status(HttpStatus.CREATED).body("Credencial registrada com sucesso");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Erro ao registrar credencial: " + e.getMessage());
		}
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
		try {
			// Validações
			if (loginRequest.getNomeUsuario() == null || loginRequest.getNomeUsuario().isEmpty()) {
				return ResponseEntity.badRequest().body("Nome de usuário é obrigatório");
			}
			if (loginRequest.getSenha() == null || loginRequest.getSenha().isEmpty()) {
				return ResponseEntity.badRequest().body("Senha é obrigatória");
			}
			
// Buscar usuário por nome de credencial
		Usuario usuario = repositorioUsuario.findByCredencialNomeUsuario(loginRequest.getNomeUsuario());
			if (usuario == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário ou senha inválidos");
			}

			// Verificar credencial única
			if (!(usuario.getCredencial() instanceof CredencialUsuarioSenha)) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário ou senha inválidos");
			}
			CredencialUsuarioSenha credencial = (CredencialUsuarioSenha) usuario.getCredencial();
			if (credencial.isInativo() || !credencial.getNomeUsuario().equals(loginRequest.getNomeUsuario())) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário ou senha inválidos");
			}
			// Validar senha usando BCrypt
			BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();
			if (!codificador.matches(loginRequest.getSenha(), credencial.getSenha())) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário ou senha inválidos");
			}

			// Atualizar último acesso
			credencial.setUltimoAcesso(new Date());
			usuario.setCredencial(credencial);
			repositorioUsuario.save(usuario);

			// Gerar JWT e incluir no header e no corpo da resposta
			String token = provedorJwt.proverJwt(credencial.getNomeUsuario());
			HttpHeaders headers = new HttpHeaders();
			headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + token);
			return ResponseEntity.ok().headers(headers)
					.body(new LoginResponse("Login realizado com sucesso", usuario.getId(), usuario.getNome(), token));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Erro ao realizar login: " + e.getMessage());
		}
	}
	
	// DTO para requisição de login
	public static class LoginRequest {
		private String nomeUsuario;
		private String senha;
		
		public LoginRequest() {}
		
		public LoginRequest(String nomeUsuario, String senha) {
			this.nomeUsuario = nomeUsuario;
			this.senha = senha;
		}
		
		public String getNomeUsuario() {
			return nomeUsuario;
		}
		
		public void setNomeUsuario(String nomeUsuario) {
			this.nomeUsuario = nomeUsuario;
		}
		
		public String getSenha() {
			return senha;
		}
		
		public void setSenha(String senha) {
			this.senha = senha;
		}
	}
	
	// DTO para resposta de login
	public static class LoginResponse {
		private String mensagem;
		private Long usuarioId;
		private String nomeUsuario;
		private String token;
		
		public LoginResponse(String mensagem, Long usuarioId, String nomeUsuario, String token) {
			this.mensagem = mensagem;
			this.usuarioId = usuarioId;
			this.nomeUsuario = nomeUsuario;
			this.token = token;
		}
		
		public String getMensagem() {
			return mensagem;
		}
		
		public void setMensagem(String mensagem) {
			this.mensagem = mensagem;
		}
		
		public Long getUsuarioId() {
			return usuarioId;
		}
		
		public void setUsuarioId(Long usuarioId) {
			this.usuarioId = usuarioId;
		}
		
		public String getNomeUsuario() {
			return nomeUsuario;
		}

		public String getToken() {
			return token;
		}
		
		public void setNomeUsuario(String nomeUsuario) {
			this.nomeUsuario = nomeUsuario;
		}
	}
}
