package com.examplo.transferencia.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferenciaTest {

    @Test
    void construtoresEPropriedadesMantemOsDados() {
        Long id = 1L;
        String contaOrigem = "1234567890";
        String contaDestino = "0987654321";
        BigDecimal valor = new BigDecimal("100.00");
        BigDecimal taxa = new BigDecimal("12.00");
        LocalDate dataTransferencia = LocalDate.now().plusDays(1);
        LocalDate dataAgendamento = LocalDate.now();

        Transferencia transferencia = new Transferencia(
                id,
                contaOrigem,
                contaDestino,
                valor,
                taxa,
                dataTransferencia,
                dataAgendamento);
        Transferencia copia = new Transferencia();
        copia.setId(transferencia.getId());
        copia.setContaOrigem(transferencia.getContaOrigem());
        copia.setContaDestino(transferencia.getContaDestino());
        copia.setValor(transferencia.getValor());
        copia.setTaxa(transferencia.getTaxa());
        copia.setDataTransferencia(transferencia.getDataTransferencia());
        copia.setDataAgendamento(transferencia.getDataAgendamento());

        assertAll(
                () -> assertEquals(id, copia.getId()),
                () -> assertEquals(contaOrigem, copia.getContaOrigem()),
                () -> assertEquals(contaDestino, copia.getContaDestino()),
                () -> assertEquals(valor, copia.getValor()),
                () -> assertEquals(taxa, copia.getTaxa()),
                () -> assertEquals(dataTransferencia, copia.getDataTransferencia()),
                () -> assertEquals(dataAgendamento, copia.getDataAgendamento()));
    }
}
