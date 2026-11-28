package br.edu.fiec.FiecLab.Features.Pedidos;

import br.edu.fiec.FiecLab.Features.Pedidos.Models.DTO.CriarPedidoDTO;
import br.edu.fiec.FiecLab.Features.Pedidos.Models.DTO.ItemPedidoRequestDTO;
import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.Pedido;
import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.StatusPedido;
import br.edu.fiec.FiecLab.Features.Pedidos.repository.PedidoRepository;
import br.edu.fiec.FiecLab.Features.Pedidos.service.CodigoPedidoGenerator;
import br.edu.fiec.FiecLab.Features.Pedidos.service.PedidoService;
import br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities.Product;
import br.edu.fiec.FiecLab.Features.Produts.Repositories.ProductRepository;
import br.edu.fiec.FiecLab.Features.User.Models.Entities.Role;
import br.edu.fiec.FiecLab.Features.User.Models.Entities.User;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Qualquer papel (CLIENTE, ROLE_ADMIN, ROLE_SUPER_ADMIN) pode fazer pedidos. */
class CriarPedidoPorPapelTest {

    @ParameterizedTest
    @EnumSource(Role.class)
    void todoPapelPodeCriarPedido(Role papel) {
        PedidoRepository pedidoRepository = mock(PedidoRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        CodigoPedidoGenerator gerador = mock(CodigoPedidoGenerator.class);
        PedidoService service = new PedidoService(pedidoRepository, productRepository,
                mock(MongoTemplate.class), gerador);

        Product produto = new Product();
        produto.setId("prod");
        produto.setName("Bequer");
        produto.setPrice(new BigDecimal("12.50"));
        when(productRepository.decrementStock("prod", 2)).thenReturn(produto);
        when(gerador.gerar()).thenReturn("ABC123");
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId("pedido1");
            return p;
        });

        User usuario = new User();
        usuario.setId("u1");
        usuario.setName("Fulano");
        usuario.setEmail("fulano@exemplo.com");
        usuario.setPosition(papel);

        var dto = service.criar(usuario, new CriarPedidoDTO(List.of(new ItemPedidoRequestDTO("prod", 2))));

        assertEquals(StatusPedido.PENDENTE, dto.status());
        assertEquals("u1", dto.usuarioId());
        assertEquals(new BigDecimal("25.00"), dto.valorTotal());
        verify(productRepository).decrementStock("prod", 2);
    }
}
