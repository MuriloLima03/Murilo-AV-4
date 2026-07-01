package com.autobots.automanager.seguranca;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.repositorios.RepositorioVeiculo;
import com.autobots.automanager.repositorios.RepositorioVenda;

@Component("segurancaService")
public class SegurancaService {
    @Autowired
    private RepositorioVeiculo repositorioVeiculo;

    @Autowired
    private RepositorioVenda repositorioVenda;

    public boolean isVeiculoOwner(Long veiculoId, Long usuarioId) {
        if (veiculoId == null || usuarioId == null) return false;
        Optional<Veiculo> opt = repositorioVeiculo.findById(veiculoId);
        if (!opt.isPresent()) return false;
        Veiculo v = opt.get();
        return v.getProprietario() != null && usuarioId.equals(v.getProprietario().getId());
    }

    public boolean isVendaOwner(Long vendaId, Long usuarioId) {
        if (vendaId == null || usuarioId == null) return false;
        Optional<Venda> opt = repositorioVenda.findById(vendaId);
        if (!opt.isPresent()) return false;
        Venda v = opt.get();
        return v.getCliente() != null && usuarioId.equals(v.getCliente().getId());
    }
}
