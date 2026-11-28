package br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;

/** Uma avaliação por usuário e produto (o índice único impede votar duas vezes). */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "avaliacoes")
@CompoundIndex(name = "usuario_produto_unico", def = "{'usuario_id': 1, 'produto_id': 1}", unique = true)
public class Avaliacao {

    @MongoId(FieldType.OBJECT_ID)
    private String id;

    // id do usuário como texto (aceita ObjectId e UUID); buscas usam MongoIds.variants
    @Field("usuario_id")
    private String usuarioId;

    @Field(name = "produto_id", targetType = FieldType.OBJECT_ID)
    private String produtoId;

    private double estrelas;

    @Field("data_avaliacao")
    private LocalDateTime dataAvaliacao;
}
