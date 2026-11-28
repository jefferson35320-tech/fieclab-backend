package br.edu.fiec.FiecLab.config;

import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

/**
 * Ids de usuário podem ser ObjectId (24 caracteres hexadecimais) ou texto livre
 * (ex.: UUID de contas criadas pelo SUPER_ADMIN_EMAIL ou por CSV).
 *
 * Os campos "usuario_id" de pedidos e avaliações guardam o id como texto, mas
 * registros antigos foram gravados como ObjectId. Para buscar os dois casos,
 * use {@code Criteria.where("usuarioId").in(MongoIds.variants(id))}.
 */
public final class MongoIds {

    private MongoIds() {
    }

    /** O id como texto e, se for um ObjectId válido, também como ObjectId. */
    public static List<Object> variants(String id) {
        List<Object> values = new ArrayList<>(2);
        values.add(id);
        if (id != null && ObjectId.isValid(id)) {
            values.add(new ObjectId(id));
        }
        return values;
    }
}
