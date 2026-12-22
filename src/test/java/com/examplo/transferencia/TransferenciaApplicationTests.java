package com.examplo.transferencia;

import com.examplo.transferencia.model.Transferencia;
import com.examplo.transferencia.repository.TransferenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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

	@Test
	void agendaTransferenciaValida() throws Exception {
		mockMvc.perform(post("/api/transferencias")
						.contentType(MediaType.APPLICATION_JSON)
						.content(corpoTransferencia(LocalDate.now().plusDays(1))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.contaOrigem").value("1234567890"))
				.andExpect(jsonPath("$.taxa").value(12.0));
	}

	@Test
	void rejeitaTransferenciaForaDoPrazoDeTaxa() throws Exception {
		mockMvc.perform(post("/api/transferencias")
						.contentType(MediaType.APPLICATION_JSON)
						.content(corpoTransferencia(LocalDate.now().plusDays(51))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erro").value(
						"Não há taxa aplicável para esta data. Transferência não permitida."));
	}

	@Test
	void rejeitaDadosInvalidosNaRequisicao() throws Exception {
		String corpo = "{\"contaOrigem\":\"123\",\"contaDestino\":\"0987654321\","
				+ "\"valor\":100.00,\"dataTransferencia\":\"" + LocalDate.now().plusDays(1) + "\"}";

		mockMvc.perform(post("/api/transferencias")
						.contentType(MediaType.APPLICATION_JSON)
						.content(corpo))
				.andExpect(status().isBadRequest());
	}

	@Test
	void listaTransferencias() throws Exception {
		Transferencia salva = repository.save(novaTransferencia(LocalDate.now().plusDays(1)));

		mockMvc.perform(get("/api/transferencias"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(salva.getId()))
				.andExpect(jsonPath("$[0].contaDestino").value("0987654321"));
	}

	private String corpoTransferencia(LocalDate data) {
		return "{\"contaOrigem\":\"1234567890\",\"contaDestino\":\"0987654321\","
				+ "\"valor\":100.00,\"dataTransferencia\":\"" + data + "\"}";
	}

	private Transferencia novaTransferencia(LocalDate data) {
		Transferencia transferencia = new Transferencia();
		transferencia.setContaOrigem("1234567890");
		transferencia.setContaDestino("0987654321");
		transferencia.setValor(new BigDecimal("100.00"));
		transferencia.setTaxa(new BigDecimal("12.00"));
		transferencia.setDataTransferencia(data);
		transferencia.setDataAgendamento(LocalDate.now());
		return transferencia;
	}
}
