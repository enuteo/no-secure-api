package bes.tcc.nosecureapi;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import bes.tcc.nosecureapi.dto.MyObject;
import bes.tcc.nosecureapi.repository.BaseObjectRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class NoSecureApiApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private BaseObjectRepository baseObjectRepository;

	@BeforeEach
	void setUpRepository() {
		when(baseObjectRepository.findByPlaca("ABC1D23"))
				.thenReturn(Optional.of(new MyObject(1L, "ABC1D23", "Honda Civic", "Preto")));
	}

	@Test
	void contextLoads() {
	}

	@Test
	void getsVehicleWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/veiculo/ABC1D23"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.placa").value("ABC1D23"))
				.andExpect(jsonPath("$.modelo").value("Honda Civic"))
				.andExpect(jsonPath("$.cor").value("Preto"));
	}

	@Test
	void returnsNotFoundWhenVehicleDoesNotExist() throws Exception {
		mockMvc.perform(get("/veiculo/NOPE123"))
				.andExpect(status().isNotFound());
	}
}
