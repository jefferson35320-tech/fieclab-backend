package br.edu.fiec.FiecLab.config;

import br.edu.fiec.FiecLab.Features.User.Models.Entities.Role;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

/**
 * Conversões extras do Mongo.
 *
 * Lê o campo "position" com Role.from, aceitando os valores antigos
 * ("SUADMIN", "ADMIN", "ROLE_CLIENTE") além dos atuais
 * (ROLE_SUPER_ADMIN, ROLE_ADMIN, CLIENTE). A gravação usa o nome do enum.
 */
@Configuration
public class MongoConversionsConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions(DataMongoProperties properties) {
        return MongoCustomConversions.create(adapter -> {
            // mantém o que o Spring Boot já configurava (spring.data.mongodb.representation.big-decimal)
            if (properties.getRepresentation().getBigDecimal() != null) {
                adapter.bigDecimal(properties.getRepresentation().getBigDecimal());
            }
            adapter.registerConverter(new StringToRoleConverter());
        });
    }

    @ReadingConverter
    static class StringToRoleConverter implements Converter<String, Role> {
        @Override
        public Role convert(String source) {
            return Role.from(source);
        }
    }
}
