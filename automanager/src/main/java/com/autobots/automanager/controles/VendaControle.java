package com.autobots.automanager.controles;

import java.util.List;
import java.util.Optional;

import com.autobots.automanager.repositorios.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;

@RestController
@RequestMapping("/vendas")
public class VendaControle {
	@Autowired
	private RepositorioUsuario repositorioUsuario;

	@Autowired
	private RepositorioMercadoria repositorioMercadoria;

	@Autowired
	private RepositorioServico repositorioServico;

	@Autowired
	private RepositorioVeiculo repositorioVeiculo;

	@Autowired
	private RepositorioVenda repositorio;

	@PreAuthorize("hasAnyRole('ADMIN','GERENTE','VENDEDOR') or @seguranca.isVendaOwner(#id, principal.id)")
	@GetMapping("/{id}")
	public ResponseEntity<Venda> obterVenda(@PathVariable long id) {
		Optional<Venda> venda = repositorio.findById(id);
		return venda.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PreAuthorize("hasAnyRole('ADMIN','GERENTE','VENDEDOR')")
	@GetMapping
	public ResponseEntity<List<Venda>> obterVendas() {
		List<Venda> vendas = repositorio.findAll();

		if (vendas.isEmpty()) {
			return ResponseEntity.noContent().build();
		}

		return ResponseEntity.ok(vendas);
	}

	@PreAuthorize("hasAnyRole('ADMIN','GERENTE','VENDEDOR')")
	@PostMapping
	public ResponseEntity<Venda> cadastrarVenda(@RequestBody Venda venda) {

		if (venda.getId() != null && repositorio.existsById(venda.getId())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}

		// Busca o veículo existente no banco
		if (venda.getVeiculo() != null && venda.getVeiculo().getId() != null) {

			Optional<Veiculo> veiculo = repositorioVeiculo.findById(venda.getVeiculo().getId());

			if (veiculo.isEmpty()) {
				return ResponseEntity.badRequest().build();
			}

			venda.setVeiculo(veiculo.get());
		}

		Venda vendaSalva = repositorio.save(venda);

		return ResponseEntity.status(HttpStatus.CREATED).body(vendaSalva);
	}

	@PreAuthorize("hasRole('ADMIN') or hasRole('GERENTE')")
	@PutMapping("/{id}")
	public ResponseEntity<Venda> atualizarVenda(@PathVariable long id,
	                                            @RequestBody Venda atualizacao) {

		Optional<Venda> vendaExistente = repositorio.findById(id);

		if (vendaExistente.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Venda venda = vendaExistente.get();

		if (atualizacao.getCadastro() != null) {
			venda.setCadastro(atualizacao.getCadastro());
		}

		if (atualizacao.getIdentificacao() != null) {
			venda.setIdentificacao(atualizacao.getIdentificacao());
		}

		if (atualizacao.getCliente() != null) {
			venda.setCliente(atualizacao.getCliente());
		}

		if (atualizacao.getFuncionario() != null) {
			venda.setFuncionario(atualizacao.getFuncionario());
		}

		if (atualizacao.getVeiculo() != null &&
				atualizacao.getVeiculo().getId() != null) {

			Optional<Veiculo> veiculo =
					repositorioVeiculo.findById(atualizacao.getVeiculo().getId());

			if (veiculo.isEmpty()) {
				return ResponseEntity.badRequest().build();
			}

			venda.setVeiculo(veiculo.get());
		}

		Venda vendaAtualizada = repositorio.save(venda);

		return ResponseEntity.ok(vendaAtualizada);
	}

	@PreAuthorize("hasRole('ADMIN') or hasRole('GERENTE')")
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluirVenda(@PathVariable long id) {

		if (!repositorio.existsById(id)) {
			return ResponseEntity.notFound().build();
		}

		repositorio.deleteById(id);

		return ResponseEntity.ok().build();
	}
}