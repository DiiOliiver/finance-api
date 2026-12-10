package br.com.finance.transacao.infra.web;

import br.com.finance.transacao.application.port.in.RegisterTransactionUseCase;
import br.com.finance.transacao.infra.web.mapper.TransactionWebMapper;
import br.com.finance.transacao.infra.web.request.RegisterTransactionRequest;
import br.com.finance.transacao.infra.web.response.TransactionHttpResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/transactions")
class TransactionController {

    // Preenchido pelo gateway a partir do token validado (E10); o cliente nunca informa o userId no corpo.
    static final String USER_ID_HEADER = "X-User-Id";

    private final RegisterTransactionUseCase registerTransaction;

    TransactionController(RegisterTransactionUseCase registerTransaction) {
        this.registerTransaction = registerTransaction;
    }

    @PostMapping
    @Operation(summary = "Register a transaction")
    @ApiResponse(responseCode = "201", description = "Transaction registered")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Account not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Business rule violated",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "conta-service unavailable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<TransactionHttpResponse> register(
            @RequestHeader(USER_ID_HEADER) UUID userId, @Valid @RequestBody RegisterTransactionRequest request) {
        var transaction = registerTransaction.register(TransactionWebMapper.toCommand(userId, request));
        // O GET /transactions/{id} ainda não existe; o Location já segue o formato que ele vai ter.
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(transaction.id())
                .toUri();
        return ResponseEntity.created(location).body(TransactionWebMapper.toHttpResponse(transaction));
    }
}
