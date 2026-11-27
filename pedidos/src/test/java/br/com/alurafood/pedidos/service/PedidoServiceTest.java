package br.com.alurafood.pedidos.service;

import br.com.alurafood.pedidos.dto.ItemDoPedidoDto;
import br.com.alurafood.pedidos.dto.PedidoDto;
import br.com.alurafood.pedidos.model.Pedido;
import br.com.alurafood.pedidos.model.Status;
import br.com.alurafood.pedidos.repository.PedidoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository repository;

    private PedidoService service;

    @BeforeEach
    void setUp() {
        service = new PedidoService(repository, new ModelMapper());
    }

    @Test
    void deveCriarPedidoComStatusRealizadoEVincularOsItens() {
        PedidoDto dto = new PedidoDto();
        dto.setItens(List.of(new ItemDoPedidoDto(null, 2, "Pizza")));
        when(repository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        PedidoDto criado = service.criarPedido(dto);

        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(repository).save(captor.capture());
        Pedido salvo = captor.getValue();

        assertThat(criado.getStatus()).isEqualTo(Status.REALIZADO);
        assertThat(salvo.getDataHora()).isNotNull();
        assertThat(salvo.getItens()).isNotEmpty()
                .allSatisfy(item -> assertThat(item.getPedido()).isSameAs(salvo));
    }

    @Test
    void deveMarcarPedidoComoPago() {
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(Status.REALIZADO);
        when(repository.porIdComItens(1L)).thenReturn(pedido);

        service.aprovaPagamentoPedido(1L);

        verify(repository).atualizaStatus(Status.PAGO, pedido);
        assertThat(pedido.getStatus()).isEqualTo(Status.PAGO);
    }

    @Test
    void deveFalharQuandoOPedidoNaoExiste() {
        when(repository.porIdComItens(5L)).thenReturn(null);

        assertThatThrownBy(() -> service.aprovaPagamentoPedido(5L))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
