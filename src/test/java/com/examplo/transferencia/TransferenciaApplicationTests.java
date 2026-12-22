package com.examplo.transferencia;

import com.examplo.transferencia.model.Transferencia;
import com.examplo.transferencia.repository.TransferenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransferenciaApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TransferenciaRepository repository;

	@BeforeEach
	void limparAgendamentos() {
		repository.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void cancelaAgendamentoExistente() throws Exception {
		Transferencia transferencia = new Transferencia();
		transferencia.setContaOrigem("1234567890");
		transferencia.setContaDestino("0987654321");
		transferencia.setValor(new BigDecimal("100.00"));
		transferencia.setTaxa(new BigDecimal("12.00"));
		transferencia.setDataTransferencia(LocalDate.now().plusDays(1));
		transferencia.setDataAgendamento(LocalDate.now());
		Transferencia salva = repository.save(transferencia);

		mockMvc.perform(delete("/api/transferencias/{id}", salva.getId()))
				.andExpect(status().isNoContent());

		assertFalse(repository.existsById(salva.getId()));
	}

	@Test
	void retornaNotFoundParaAgendamentoInexistente() throws Exception {
		mockMvc.perform(delete("/api/transferencias/{id}", Long.MAX_VALUE))
				.andExpect(status().isNotFound());
	}
}
