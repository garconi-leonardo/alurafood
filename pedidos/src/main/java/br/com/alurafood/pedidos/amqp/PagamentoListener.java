package br.com.alurafood.pedidos.amqp;

import br.com.alurafood.pedidos.dto.PagamentoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class PagamentoListener {

    private static final Logger log = LoggerFactory.getLogger(PagamentoListener.class);

    @RabbitListener(queues = PedidoAMQPConfiguration.FILA_DETALHES_PEDIDO)
    public void recebeMensagem(@Payload PagamentoDto pagamento) {
        log.info("Pagamento {} recebido para o pedido {}: valor R$ {}, status {}",
                pagamento.getId(),
                pagamento.getPedidoId(),
                pagamento.getValor(),
                pagamento.getStatus());
    }
}
