package br.com.alurafood.pagamentos.service;

import br.com.alurafood.pagamentos.http.PedidoClient;
import br.com.alurafood.pagamentos.model.Pagamento;
import br.com.alurafood.pagamentos.model.Status;
import br.com.alurafood.pagamentos.repository.PagamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository repository;

    @Mock
    private PedidoClient pedidoClient;

    private PagamentoService service;

    @BeforeEach
    void setUp() {
        service = new PagamentoService(repository, new ModelMapper(), pedidoClient);
    }

    @Test
    void deveConfirmarOPagamentoEAvisarOServicoDePedidos() {
        Pagamento pagamento = pagamento();
        when(repository.findById(1L)).thenReturn(Optional.of(pagamento));

        service.confirmarPagamento(1L);

        assertThat(pagamento.getStatus()).isEqualTo(Status.CONFIRMADO);
        verify(repository).save(pagamento);
        verify(pedidoClient).atualizaPagamento(10L);
    }

    @Test
    void deveMarcarComoConfirmadoSemIntegracaoNoFallback() {
        Pagamento pagamento = pagamento();
        when(repository.findById(1L)).thenReturn(Optional.of(pagamento));

        service.alteraStatus(1L);

        assertThat(pagamento.getStatus()).isEqualTo(Status.CONFIRMADO_SEM_INTEGRACAO);
        verifyNoInteractions(pedidoClient);
    }

    @Test
    void deveFalharAoConfirmarPagamentoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.confirmarPagamento(99L))
                .isInstanceOf(EntityNotFoundException.class);
        verifyNoInteractions(pedidoClient);
    }

    private Pagamento pagamento() {
        Pagamento pagamento = new Pagamento();
        pagamento.setId(1L);
        pagamento.setPedidoId(10L);
        pagamento.setStatus(Status.CRIADO);
        return pagamento;
    }
}
