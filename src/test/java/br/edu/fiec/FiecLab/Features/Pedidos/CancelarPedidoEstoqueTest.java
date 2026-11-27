package br.edu.fiec.FiecLab.Features.Pedidos;

import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.ItemPedido;
import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.Pedido;
import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.StatusPedido;
import br.edu.fiec.FiecLab.Features.Pedidos.repository.PedidoRepository;
import br.edu.fiec.FiecLab.Features.Pedidos.service.CodigoPedidoGenerator;
import br.edu.fiec.FiecLab.Features.Pedidos.service.PedidoService;
import br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities.Product;
import br.edu.fiec.FiecLab.Features.Produts.Repositories.ProductRepository;
import br.edu.fiec.FiecLab.Features.User.Models.Entities.Role;
import br.edu.fiec.FiecLab.Features.User.Models.Entities.User;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Ao cancelar, a quantidade de cada item volta para o estoque do produto. */
class CancelarPedidoEstoqueTest {

    private PedidoRepository pedidoRepository;
    private MongoTemplate mongoTemplate;
    private PedidoService service;
    private Pedido pedido;
    private User dono;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        mongoTemplate = mock(MongoTemplate.class);
        service = new PedidoService(pedidoRepository, mock(ProductRepository.class), mongoTemplate,
                mock(CodigoPedidoGenerator.class));

        dono = new User();
        dono.setId("u1");
        dono.setPosition(Role.CLIENTE);

        pedido = new Pedido();
        pedido.setId("p1");
        pedido.setUsuarioId("u1");
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setItens(List.of(
                new ItemPedido("prodA", "Bequer", 3, new BigDecimal("10.00")),
                new ItemPedido("prodB", "Luva", 2, new BigDecimal("5.00"))));
        when(pedidoRepository.findById("p1")).thenReturn(Optional.of(pedido));

        // simula o findAndModify do Mongo devolvendo o pedido com o novo status
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class),
                any(FindAndModifyOptions.class), eq(Pedido.class)))
                .thenAnswer(inv -> {
                    Update update = inv.getArgument(1);
                    Pedido novo = new Pedido();
                    novo.setId(pedido.getId());
                    novo.setUsuarioId(pedido.getUsuarioId());
                    novo.setItens(pedido.getItens());
                    novo.setStatus((StatusPedido) ((Document) update.getUpdateObject().get("$set")).get("status"));
                    return novo;
                });
    }

    @Test
    void clienteCancelandoDevolveCadaItemAoEstoque() {
        var dto = service.cancelar(dono, "p1");

        assertEquals(StatusPedido.CANCELADO, dto.status());
        ArgumentCaptor<Update> updates = ArgumentCaptor.forClass(Update.class);
        verify(mongoTemplate, times(2)).updateFirst(any(Query.class), updates.capture(), eq(Product.class));
        List<Object> devolvidos = updates.getAllValues().stream()
                .map(u -> ((Document) u.getUpdateObject().get("$inc")).get("estoque.quantidade"))
                .toList();
        assertEquals(List.of(3, 2), devolvidos);
    }

    @Test
    void adminMudandoStatusParaCanceladoTambemDevolve() {
        User admin = new User();
        admin.setId("adm");
        admin.setPosition(Role.ROLE_ADMIN);

        service.atualizarStatus(admin, "p1", StatusPedido.CANCELADO);

        verify(mongoTemplate, times(2)).updateFirst(any(Query.class), any(Update.class), eq(Product.class));
    }

    @Test
    void outrosStatusNaoMexemNoEstoque() {
        User admin = new User();
        admin.setId("adm");
        admin.setPosition(Role.ROLE_SUPER_ADMIN);

        service.atualizarStatus(admin, "p1", StatusPedido.PAGO);

        verify(mongoTemplate, never()).updateFirst(any(Query.class), any(Update.class), eq(Product.class));
    }
}
