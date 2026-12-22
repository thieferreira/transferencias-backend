package com.examplo.transferencia.service;

import com.examplo.transferencia.model.Transferencia;
import com.examplo.transferencia.repository.TransferenciaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock
    private TransferenciaRepository repository;

    @InjectMocks
    private TransferenciaService service;

    @ParameterizedTest
    @CsvSource({
            "0, 28.00",
            "1, 12.00",
            "10, 12.00",
            "11, 82.00",
            "20, 82.00",
            "21, 69.00",
            "30, 69.00",
            "31, 47.00",
            "40, 47.00",
            "41, 17.00",
            "50, 17.00"
    })
    void calculaTaxaNosLimitesDeCadaFaixa(long dias, String taxaEsperada) {
        BigDecimal taxa = service.calcularTaxa(new BigDecimal("1000.00"), dias);

        assertEquals(0, taxa.compareTo(new BigDecimal(taxaEsperada)));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 51})
    void rejeitaCalculoDeTaxaForaDasFaixas(long dias) {
        RuntimeException erro = assertThrows(
                RuntimeException.class,
                () -> service.calcularTaxa(new BigDecimal("1000.00"), dias));

        assertEquals("Não há taxa aplicável", erro.getMessage());
    }

    @Test
    void agendaTransferenciaEPreencheTaxaEDateDeAgendamento() {
        LocalDate hoje = LocalDate.now();
        Transferencia transferencia = novaTransferencia(hoje.plusDays(1));
        when(repository.save(any(Transferencia.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        Transferencia salva = service.agendar(transferencia);

        assertSame(transferencia, salva);
        assertEquals(0, salva.getTaxa().compareTo(new BigDecimal("12.00")));
        assertEquals(hoje, salva.getDataAgendamento());
        verify(repository).save(transferencia);
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 51})
    void rejeitaAgendamentoForaDoPrazo(long dias) {
        Transferencia transferencia = novaTransferencia(LocalDate.now().plusDays(dias));

        RuntimeException erro = assertThrows(
                RuntimeException.class,
                () -> service.agendar(transferencia));

        assertEquals(
                "Não há taxa aplicável para esta data. Transferência não permitida.",
                erro.getMessage());
        verify(repository, never()).save(any(Transferencia.class));
    }

    @Test
    void listaTodosOsAgendamentos() {
        Transferencia transferencia = novaTransferencia(LocalDate.now().plusDays(1));
        java.util.List<Transferencia> transferencias = Collections.singletonList(transferencia);
        when(repository.findAll()).thenReturn(transferencias);

        assertSame(transferencias, service.listarTodos());
        verify(repository).findAll();
    }

    @Test
    void cancelaAgendamentoExistente() {
        Transferencia transferencia = novaTransferencia(LocalDate.now().plusDays(1));
        when(repository.findById(1L)).thenReturn(Optional.of(transferencia));

        assertTrue(service.cancelar(1L));
        verify(repository).delete(transferencia);
    }

    @Test
    void informaQuandoAgendamentoNaoExisteParaCancelar() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertFalse(service.cancelar(1L));
        verify(repository, never()).delete(any(Transferencia.class));
    }

    private Transferencia novaTransferencia(LocalDate data) {
        Transferencia transferencia = new Transferencia();
        transferencia.setContaOrigem("1234567890");
        transferencia.setContaDestino("0987654321");
        transferencia.setValor(new BigDecimal("100.00"));
        transferencia.setDataTransferencia(data);
        return transferencia;
    }
}
