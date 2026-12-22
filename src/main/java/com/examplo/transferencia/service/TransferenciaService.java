package com.examplo.transferencia.service;

import com.examplo.transferencia.model.Transferencia;
import com.examplo.transferencia.repository.TransferenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class TransferenciaService {

    @Autowired
    private TransferenciaRepository repository;

    public Transferencia agendar(Transferencia transferencia) {
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), transferencia.getDataTransferencia());

        if (dias < 0 || dias > 50) {
            throw new RuntimeException("Não há taxa aplicável para esta data. Transferência não permitida.");
        }

        BigDecimal taxa = calcularTaxa(transferencia.getValor(), dias);
        transferencia.setTaxa(taxa);
        transferencia.setDataAgendamento(LocalDate.now());

        return repository.save(transferencia);
    }

    public BigDecimal calcularTaxa(BigDecimal valor, long dias) {
        if (dias == 0) {
            return new BigDecimal("3.00").add(valor.multiply(new BigDecimal("0.025")));
        }
        if (dias >= 1 && dias <= 10) {
            return new BigDecimal("12.00");
        }
        if (dias >= 11 && dias <= 20) {
            return valor.multiply(new BigDecimal("0.082"));
        }
        if (dias >= 21 && dias <= 30) {
            return valor.multiply(new BigDecimal("0.069"));
        }
        if (dias >= 31 && dias <= 40) {
            return valor.multiply(new BigDecimal("0.047"));
        }
        if (dias >= 41 && dias <= 50) {
            return valor.multiply(new BigDecimal("0.017"));
        }
        throw new RuntimeException("Não há taxa aplicável");
    }

    public List<Transferencia> listarTodos() {
        return repository.findAll();
    }

    public boolean cancelar(Long id) {
        Optional<Transferencia> transferencia = repository.findById(id);
        if (!transferencia.isPresent()) {
            return false;
        }
        repository.delete(transferencia.get());
        return true;
    }
}