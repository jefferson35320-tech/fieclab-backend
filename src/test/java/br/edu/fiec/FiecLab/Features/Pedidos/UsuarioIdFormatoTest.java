package br.edu.fiec.FiecLab.Features.Pedidos;

import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.ItemPedido;
import br.edu.fiec.FiecLab.Features.Pedidos.Models.Entities.Pedido;
import br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities.Avaliacao;
import br.edu.fiec.FiecLab.config.MongoIds;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.convert.QueryMapper;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Usuários podem ter id ObjectId (24 hex) ou outro formato (ex.: UUID).
 * Antes, "usuario_id" forçava ObjectId e quebrava com
 * "state should be: hexString has 24 characters" para ids em UUID.
 */
class UsuarioIdFormatoTest {

    private static final String UUID_ID = "3c314187-29e2-4cbc-85b2-6aa11ddba341";
    private static final String HEX_ID = "6b08d37a2a2543ff847d3424";

    private MappingMongoConverter converter;
    private MongoMappingContext context;

    @BeforeEach
    void setUp() {
        // mesma configuração de tipos simples (datas, BigDecimal...) que o Spring usa
        MongoCustomConversions conversions = MongoCustomConversions.create(adapter -> { });
        context = new MongoMappingContext();
        context.setSimpleTypeHolder(conversions.getSimpleTypeHolder());
        context.afterPropertiesSet();
        converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, context);
        converter.setCustomConversions(conversions);
        converter.afterPropertiesSet();
    }

    @Test
    void pedidoDeUsuarioComIdUuidPodeSerGravado() {
        Pedido pedido = new Pedido();
        pedido.setUsuarioId(UUID_ID);
        pedido.setItens(List.of(new ItemPedido(HEX_ID, "Bequer", 1, new BigDecimal("10.00"))));

        Document doc = new Document();
        assertDoesNotThrow(() -> converter.write(pedido, doc));
        assertEquals(UUID_ID, doc.get("usuario_id"));
    }

    @Test
    void avaliacaoDeUsuarioComIdUuidPodeSerGravada() {
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setUsuarioId(UUID_ID);
        avaliacao.setProdutoId(HEX_ID);
        avaliacao.setEstrelas(5);

        Document doc = new Document();
        assertDoesNotThrow(() -> converter.write(avaliacao, doc));
        assertEquals(UUID_ID, doc.get("usuario_id"));
    }

    @Test
    void buscaPorUsuarioAceitaTextoEObjectId() {
        QueryMapper mapper = new QueryMapper(converter);
        Query query = new Query(Criteria.where("usuarioId").in(MongoIds.variants(HEX_ID)));

        Document mapped = mapper.getMappedObject(query.getQueryObject(), context.getPersistentEntity(Pedido.class));
        List<?> valores = (List<?>) ((Document) mapped.get("usuario_id")).get("$in");

        assertTrue(valores.contains(HEX_ID), "deve achar pedidos com usuario_id em texto");
        assertTrue(valores.contains(new ObjectId(HEX_ID)), "deve achar pedidos antigos com usuario_id ObjectId");
    }

    @Test
    void buscaPorUsuarioUuidNaoQuebra() {
        QueryMapper mapper = new QueryMapper(converter);
        Query query = new Query(Criteria.where("usuarioId").in(MongoIds.variants(UUID_ID)));

        Document mapped = assertDoesNotThrow(() ->
                mapper.getMappedObject(query.getQueryObject(), context.getPersistentEntity(Pedido.class)));
        assertEquals(List.of(UUID_ID), ((Document) mapped.get("usuario_id")).get("$in"));
    }
}
