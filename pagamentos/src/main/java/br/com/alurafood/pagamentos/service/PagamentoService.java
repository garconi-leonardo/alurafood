package br.com.alurafood.pagamentos.service;

import br.com.alurafood.pagamentos.dto.PagamentoDto;
import br.com.alurafood.pagamentos.http.PedidoClient;
import br.com.alurafood.pagamentos.model.Pagamento;
import br.com.alurafood.pagamentos.model.Status;
import br.com.alurafood.pagamentos.repository.PagamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoService {

    private final PagamentoRepository repository;
    private final ModelMapper modelMapper;
    private final PedidoClient pedidoClient;

    public PagamentoService(PagamentoRepository repository, ModelMapper modelMapper, PedidoClient pedidoClient) {
        this.repository = repository;
        this.modelMapper = modelMapper;
        this.pedidoClient = pedidoClient;
    }

    @Transactional(readOnly = true)
    public Page<PagamentoDto> obterTodos(Pageable paginacao) {
        return repository.findAll(paginacao)
                .map(p -> modelMapper.map(p, PagamentoDto.class));
    }

    @Transactional(readOnly = true)
    public PagamentoDto obterPorId(Long id) {
        return modelMapper.map(buscar(id), PagamentoDto.class);
    }

    @Transactional
    public PagamentoDto criarPagamento(PagamentoDto dto) {
        Pagamento pagamento = modelMapper.map(dto, Pagamento.class);
        pagamento.setStatus(Status.CRIADO);
        return modelMapper.map(repository.save(pagamento), PagamentoDto.class);
    }

    @Transactional
    public PagamentoDto atualizarPagamento(Long id, PagamentoDto dto) {
        Pagamento existente = buscar(id);
        Pagamento pagamento = modelMapper.map(dto, Pagamento.class);
        pagamento.setId(id);
        pagamento.setStatus(dto.getStatus() != null ? dto.getStatus() : existente.getStatus());
        return modelMapper.map(repository.save(pagamento), PagamentoDto.class);
    }

    @Transactional
    public void excluirPagamento(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void confirmarPagamento(Long id) {
        Pagamento pagamento = buscar(id);
        pagamento.setStatus(Status.CONFIRMADO);
        repository.save(pagamento);
        pedidoClient.atualizaPagamento(pagamento.getPedidoId());
    }

    @Transactional
    public void alteraStatus(Long id) {
        Pagamento pagamento = buscar(id);
        pagamento.setStatus(Status.CONFIRMADO_SEM_INTEGRACAO);
        repository.save(pagamento);
    }

    private Pagamento buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pagamento " + id + " não encontrado"));
    }
}
