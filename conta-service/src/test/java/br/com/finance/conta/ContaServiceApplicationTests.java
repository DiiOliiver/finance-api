package br.com.finance.conta;

import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class ContaServiceApplicationTests {

	// Provisório: o adaptador Mongo da porta só chega na E2·T3; depois este mock sai.
	@MockitoBean
	private AccountRepositoryPort accountRepository;

	@Test
	void contextLoads() {
	}

}
