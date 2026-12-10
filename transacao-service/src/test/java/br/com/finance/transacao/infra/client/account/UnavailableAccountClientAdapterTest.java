package br.com.finance.transacao.infra.client.account;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.ACCOUNT_ID;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.finance.commons.exception.ServiceUnavailableException;
import org.junit.jupiter.api.Test;

class UnavailableAccountClientAdapterTest {

    private final UnavailableAccountClientAdapter adapter = new UnavailableAccountClientAdapter();

    @Test
    void shouldReportAccountServiceAsUnavailable() {
        // dado / quando / então
        assertThatThrownBy(() -> adapter.findById(ACCOUNT_ID))
                .isInstanceOf(ServiceUnavailableException.class)
                .hasMessage("conta-service is unavailable");
    }
}
