package br.edu.fiec.FiecLab.Features.Produts;

import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.Pedido;
import br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities.Avaliacao;
import br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities.Product;
import br.edu.fiec.FiecLab.Features.Produts.Repositories.AvaliacaoRepository;
import br.edu.fiec.FiecLab.Features.Produts.Repositories.ProductRepository;
import br.edu.fiec.FiecLab.Features.Produts.Services.ProductService;
import br.edu.fiec.FiecLab.Features.Produts.Services.S3StorageService;
import br.edu.fiec.FiecLab.Features.User.Models.Entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Só avalia quem concluiu a compra do produto, e uma vez só. */
class AvaliacaoRegrasTest {

    private ProductRepository productRepository;
    private AvaliacaoRepository avaliacaoRepository;
    private MongoTemplate mongoTemplate;
    private ProductService service;
    private User cliente;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        avaliacaoRepository = mock(AvaliacaoRepository.class);
        mongoTemplate = mock(MongoTemplate.class);
        service = new ProductService(productRepository, mock(S3StorageService.class),
                avaliacaoRepository, mongoTemplate);

        cliente = new User();
        cliente.setId("u1");
        when(productRepository.existsById("prod")).thenReturn(true);
        when(avaliacaoRepository.insert(any(Avaliacao.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private void comprou(boolean valor) {
        when(mongoTemplate.exists(any(Query.class), eq(Pedido.class))).thenReturn(valor);
    }

    @Test
    void semCompraConcluidaNaoAvalia() {
        comprou(false);

        var e = assertThrows(ResponseStatusException.class, () -> service.rate("prod", 5, cliente));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
        verify(productRepository, never()).addRating(anyString(), anyDouble());
    }

    @Test
    void comCompraConcluidaAvaliaESomaNoProduto() {
        comprou(true);
        Product p = new Product();
        p.setId("prod");
        p.setValorAvaliacaoTotal(4);
        p.setAvaliacaoTotais(1);
        when(productRepository.addRating("prod", 4)).thenReturn(p);

        var dto = service.rate("prod", 4, cliente);

        assertEquals(1, dto.avaliacaoTotais());
        verify(avaliacaoRepository).insert(any(Avaliacao.class));
    }

    @Test
    void segundaAvaliacaoDoMesmoUsuarioEhRecusada() {
        comprou(true);
        when(avaliacaoRepository.insert(any(Avaliacao.class))).thenThrow(new DuplicateKeyException("dup"));

        var e = assertThrows(ResponseStatusException.class, () -> service.rate("prod", 5, cliente));
        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
        verify(productRepository, never()).addRating(anyString(), anyDouble());
    }

    @Test
    void pedidoPagoEnviadoOuEntregueLiberaAvaliacao() {
        comprou(true);
        service.avaliacaoStatus("prod", cliente);

        var captor = org.mockito.ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).exists(captor.capture(), eq(Pedido.class));
        String filtro = captor.getValue().getQueryObject().toString();
        assertTrue(filtro.contains("PAGO"), filtro);
        assertTrue(filtro.contains("ENVIADO"), filtro);
        assertTrue(filtro.contains("ENTREGUE"), filtro);
        assertFalse(filtro.contains("PENDENTE"), filtro);
        assertFalse(filtro.contains("CANCELADO"), filtro);
    }

    @Test
    void semLoginNaoAvalia() {
        var e = assertThrows(ResponseStatusException.class, () -> service.rate("prod", 5, null));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatusCode());
    }

    @Test
    void statusInformaSePodeAvaliar() {
        comprou(true);
        when(avaliacaoRepository.findByUsuarioIdAndProdutoId("u1", "prod")).thenReturn(Optional.empty());
        assertTrue(service.avaliacaoStatus("prod", cliente).podeAvaliar());

        Avaliacao feita = new Avaliacao();
        feita.setEstrelas(4.5);
        when(avaliacaoRepository.findByUsuarioIdAndProdutoId("u1", "prod")).thenReturn(Optional.of(feita));
        var status = service.avaliacaoStatus("prod", cliente);
        assertFalse(status.podeAvaliar());
        assertTrue(status.jaAvaliou());
        assertEquals(4.5, status.estrelas());
    }
}
