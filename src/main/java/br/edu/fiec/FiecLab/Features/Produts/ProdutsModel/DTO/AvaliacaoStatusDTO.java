package br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.DTO;

/**
 * Situação do usuário logado em relação à avaliação de um produto.
 * podeAvaliar: comprou (pedido entregue) e ainda não avaliou.
 * estrelas: a nota dada, se já avaliou.
 */
public record AvaliacaoStatusDTO(
        boolean podeAvaliar,
        boolean jaAvaliou,
        boolean comprou,
        Double estrelas
) {
}
