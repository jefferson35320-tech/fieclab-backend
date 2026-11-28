package br.edu.fiec.FiecLab.Features.Produts.ProdutsModel.Entities;

/**
 * Categorias da loja: HIGIENE, LIMPEZA e CAMA_MESA_E_BANHO.
 *
 * Os valores antigos (REAGENTE, VIDRARIA, EQUIPAMENTO, EPI, OUTROS) continuam
 * aqui apenas para que produtos já gravados com eles possam ser lidos. Não use
 * em produtos novos: o site só oferece as três categorias atuais.
 */
public enum Categoria {
    HIGIENE,
    LIMPEZA,
    CAMA_MESA_E_BANHO,

    @Deprecated REAGENTE,
    @Deprecated VIDRARIA,
    @Deprecated EQUIPAMENTO,
    @Deprecated EPI,
    @Deprecated OUTROS
}
