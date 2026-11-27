package br.com.alurafood.pedidos.dto;

import br.com.alurafood.pedidos.model.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PedidoDto {

    private Long id;
    private LocalDateTime dataHora;
    private Status status;

    @Valid
    @NotEmpty
    private List<ItemDoPedidoDto> itens = new ArrayList<>();
}
